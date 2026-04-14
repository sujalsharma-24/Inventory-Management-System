package com.ims.service;

import com.ims.dto.PurchaseItemDTO;
import com.ims.dto.PurchaseRequestDTO;
import com.ims.enums.ChangeType;
import com.ims.exception.ResourceNotFoundException;
import com.ims.model.*;
import com.ims.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for purchase-related business operations.
 * Handles creating purchase orders, adding stock, and creating stock logs.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PurchaseService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final UserRepository userRepository;
    private final StockLogRepository stockLogRepository;

    /**
     * Create a new purchase order.
     * Creates purchase items, adds stock to products, and creates stock logs.
     *
     * @param dto      the purchase request containing items
     * @param username the username of the user creating the purchase
     * @return the created PurchaseOrder
     */
    public PurchaseOrder createPurchase(PurchaseRequestDTO dto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", dto.getSupplierId()));

        PurchaseOrder purchaseOrder = PurchaseOrder.builder()
                .supplier(supplier)
                .user(user)
                .items(new ArrayList<>())
                .totalCost(BigDecimal.ZERO)
                .purchaseDate(LocalDateTime.now())
                .status("COMPLETED")
                .build();

        BigDecimal totalCost = BigDecimal.ZERO;

        // Process each purchase item
        for (PurchaseItemDTO itemDto : dto.getItems()) {
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemDto.getProductId()));

            BigDecimal subtotal = itemDto.getUnitCost()
                    .multiply(BigDecimal.valueOf(itemDto.getQuantity()));

            PurchaseItem purchaseItem = PurchaseItem.builder()
                    .purchaseOrder(purchaseOrder)
                    .product(product)
                    .quantity(itemDto.getQuantity())
                    .unitCost(itemDto.getUnitCost())
                    .subtotal(subtotal)
                    .build();

            purchaseOrder.getItems().add(purchaseItem);
            totalCost = totalCost.add(subtotal);

            // Add stock
            product.setQuantityInStock(product.getQuantityInStock() + itemDto.getQuantity());
            productRepository.save(product);

            // Create stock log
            StockLog stockLog = StockLog.builder()
                    .product(product)
                    .user(user)
                    .quantityChanged(itemDto.getQuantity())
                    .changeType(ChangeType.PURCHASE)
                    .reason("Purchase Order")
                    .build();
            stockLogRepository.save(stockLog);
        }

        purchaseOrder.setTotalCost(totalCost);
        return purchaseOrderRepository.save(purchaseOrder);
    }

    /**
     * Get all purchase orders.
     */
    @Transactional(readOnly = true)
    public List<PurchaseOrder> getAllPurchases() {
        return purchaseOrderRepository.findAll();
    }

    /**
     * Get a purchase order by ID.
     */
    @Transactional(readOnly = true)
    public PurchaseOrder getPurchaseById(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", "id", id));
    }

    /**
     * Get purchase orders by date range.
     */
    @Transactional(readOnly = true)
    public List<PurchaseOrder> getPurchasesByDateRange(LocalDateTime start, LocalDateTime end) {
        return purchaseOrderRepository.findByPurchaseDateBetween(start, end);
    }

    /**
     * Generate CSV report of all purchases.
     *
     * @return list of string arrays representing CSV rows
     */
    public List<String[]> generatePurchaseCsvReport() {
        List<PurchaseOrder> purchases = purchaseOrderRepository.findAll();
        List<String[]> rows = new ArrayList<>();

        // Header row
        rows.add(new String[]{"Purchase ID", "Date", "Supplier", "User", "Total Cost", "Status"});

        // Data rows
        for (PurchaseOrder purchase : purchases) {
            rows.add(new String[]{
                    String.valueOf(purchase.getPurchaseId()),
                    purchase.getPurchaseDate().toString(),
                    purchase.getSupplier().getSupplierName(),
                    purchase.getUser().getUsername(),
                    purchase.getTotalCost().toString(),
                    purchase.getStatus()
            });
        }

        return rows;
    }
}
