package com.ims.repository;

import com.ims.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Supplier entity operations.
 */
@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    /**
     * Find a supplier by name.
     */
    Optional<Supplier> findBySupplierName(String name);

    /**
     * Find all suppliers by active status.
     */
    List<Supplier> findAllByIsActive(boolean isActive);

    /**
     * Check if a supplier exists by phone number.
     */
    boolean existsByPhone(String phone);
}
