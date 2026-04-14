package com.ims.service;

import com.ims.dto.SupplierDTO;
import com.ims.exception.DuplicateResourceException;
import com.ims.exception.ResourceNotFoundException;
import com.ims.model.Supplier;
import com.ims.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for supplier-related business operations.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class SupplierService {

    private final SupplierRepository supplierRepository;

    /**
     * Get all suppliers.
     */
    @Transactional(readOnly = true)
    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    /**
     * Get all active suppliers.
     */
    @Transactional(readOnly = true)
    public List<Supplier> getActiveSuppliers() {
        return supplierRepository.findAllByIsActive(true);
    }

    /**
     * Get a supplier by ID.
     */
    @Transactional(readOnly = true)
    public Supplier getSupplierById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", id));
    }

    /**
     * Create a new supplier.
     */
    public Supplier createSupplier(SupplierDTO dto) {
        // Check for duplicate phone
        if (dto.getPhone() != null && !dto.getPhone().isEmpty()) {
            if (supplierRepository.existsByPhone(dto.getPhone())) {
                throw new DuplicateResourceException("Supplier", "phone", dto.getPhone());
            }
        }

        Supplier supplier = Supplier.builder()
                .supplierName(dto.getSupplierName())
                .contactPerson(dto.getContactPerson())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .build();

        return supplierRepository.save(supplier);
    }

    /**
     * Update an existing supplier.
     */
    public Supplier updateSupplier(Long id, SupplierDTO dto) {
        Supplier supplier = getSupplierById(id);

        // Check for duplicate phone if changed
        if (dto.getPhone() != null && !dto.getPhone().equals(supplier.getPhone())) {
            if (supplierRepository.existsByPhone(dto.getPhone())) {
                throw new DuplicateResourceException("Supplier", "phone", dto.getPhone());
            }
        }

        supplier.setSupplierName(dto.getSupplierName());
        supplier.setContactPerson(dto.getContactPerson());
        supplier.setPhone(dto.getPhone());
        supplier.setEmail(dto.getEmail());
        supplier.setAddress(dto.getAddress());
        if (dto.getIsActive() != null) {
            supplier.setIsActive(dto.getIsActive());
        }

        return supplierRepository.save(supplier);
    }

    /**
     * Soft delete a supplier (sets isActive to false).
     */
    public void deactivateSupplier(Long id) {
        Supplier supplier = getSupplierById(id);
        supplier.setIsActive(false);
        supplierRepository.save(supplier);
    }
}
