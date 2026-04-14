package com.ims.service;

import com.ims.dto.SaleItemDTO;
import com.ims.dto.SaleRequestDTO;
import com.ims.enums.ChangeType;
import com.ims.exception.InsufficientStockException;
import com.ims.exception.ResourceNotFoundException;
import com.ims.model.*;
import com.ims.repository.ProductRepository;
import com.ims.repository.SalesOrderRepository;
import com.ims.repository.StockLogRepository;
import com.ims.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for sales-related business operations.
 * Handles creating sales orders, validating stock, and updating inventory.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class SalesService {

    private final SalesOrderRepository salesOrderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StockLogRepository stockLogRepository;

    /**
     * Create a new sales order.
     * Validates stock, creates sale items, deducts stock, and creates stock logs.
     *
     * @param dto       the sale request containing items
     * @param username  the username of the user creating the sale
     * @return the created SalesOrder
     * @throws InsufficientStockException if any product has insufficient stock
     */
    public SalesOrder createSale(SaleRequestDTO dto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        SalesOrder salesOrder = SalesOrder.builder()
                .user(user)
                .items(new ArrayList<>())
                .totalAmount(BigDecimal.ZERO)
                .saleDate(LocalDateTime.now())
                .status("COMPLETED")
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Process each sale item
        for (SaleItemDTO itemDto : dto.getItems()) {
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemDto.getProductId()));

            // Validate sufficient stock
            if (product.getQuantityInStock() < itemDto.getQuantity()) {
                throw new InsufficientStockException(
                        product.getProductName(),
                        itemDto.getQuantity(),
                        product.getQuantityInStock()
                );
            }

            BigDecimal subtotal = product.getUnitPrice()
                    .multiply(BigDecimal.valueOf(itemDto.getQuantity()));

            SaleItem saleItem = SaleItem.builder()
                    .salesOrder(salesOrder)
                    .product(product)
                    .quantity(itemDto.getQuantity())
                    .unitPrice(product.getUnitPrice())
                    .subtotal(subtotal)
                    .build();

            salesOrder.getItems().add(saleItem);
            totalAmount = totalAmount.add(subtotal);

            // Deduct stock
            product.setQuantityInStock(product.getQuantityInStock() - itemDto.getQuantity());
            productRepository.save(product);

            // Create stock log
            StockLog stockLog = StockLog.builder()
                    .product(product)
                    .user(user)
                    .quantityChanged(-itemDto.getQuantity())
                    .changeType(ChangeType.SALE)
                    .reason("Sale Order")
                    .build();
            stockLogRepository.save(stockLog);
        }

        salesOrder.setTotalAmount(totalAmount);
        return salesOrderRepository.save(salesOrder);
    }

    /**
     * Get all sales orders.
     */
    @Transactional(readOnly = true)
    public List<SalesOrder> getAllSales() {
        return salesOrderRepository.findAll();
    }

    /**
     * Get a sales order by ID.
     */
    @Transactional(readOnly = true)
    public SalesOrder getSaleById(Long id) {
        return salesOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SalesOrder", "id", id));
    }

    /**
     * Get sales orders by date range.
     */
    @Transactional(readOnly = true)
    public List<SalesOrder> getSalesByDateRange(LocalDateTime start, LocalDateTime end) {
        return salesOrderRepository.findBySaleDateBetween(start, end);
    }

    /**
     * Get total sales amount for a specific date.
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalSalesForDate(LocalDate date) {
        BigDecimal total = salesOrderRepository.sumTotalByDate(date);
        return total != null ? total : BigDecimal.ZERO;
    }

    /**
     * Generate CSV report of all sales.
     *
     * @return list of string arrays representing CSV rows
     */
    public List<String[]> generateSalesCsvReport() {
        List<SalesOrder> sales = salesOrderRepository.findAll();
        List<String[]> rows = new ArrayList<>();

        // Header row
        rows.add(new String[]{"Sale ID", "Date", "User", "Total Amount", "Status"});

        // Data rows
        for (SalesOrder sale : sales) {
            rows.add(new String[]{
                    String.valueOf(sale.getSaleId()),
                    sale.getSaleDate().toString(),
                    sale.getUser().getUsername(),
                    sale.getTotalAmount().toString(),
                    sale.getStatus()
            });
        }

        return rows;
    }
}
