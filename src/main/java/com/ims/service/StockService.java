package com.ims.service;

import com.ims.dto.StockAdjustmentDTO;
import com.ims.enums.ChangeType;
import com.ims.exception.ResourceNotFoundException;
import com.ims.model.Product;
import com.ims.model.StockLog;
import com.ims.model.User;
import com.ims.repository.ProductRepository;
import com.ims.repository.StockLogRepository;
import com.ims.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for stock management and audit operations.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class StockService {

    private final ProductRepository productRepository;
    private final StockLogRepository stockLogRepository;
    private final UserRepository userRepository;

    /**
     * Get all products with low stock (below minimum threshold).
     *
     * @return list of products with low stock
     */
    @Transactional(readOnly = true)
    public List<Product> getLowStockAlerts() {
        return productRepository.findLowStockProducts();
    }

    /**
     * Get stock change history for a specific product.
     *
     * @param productId the product ID
     * @return list of stock logs for the product
     */
    @Transactional(readOnly = true)
    public List<StockLog> getStockHistory(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        return stockLogRepository.findByProduct(product);
    }

    /**
     * Perform a manual stock adjustment.
     *
     * @param dto      the adjustment details
     * @param username the username of the user making the adjustment
     * @return the updated product
     */
    public Product manualStockAdjustment(StockAdjustmentDTO dto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", dto.getProductId()));

        // Update stock
        int newQuantity = product.getQuantityInStock() + dto.getQuantityChanged();
        if (newQuantity < 0) {
            throw new IllegalArgumentException(
                    "Adjustment would result in negative stock. Current: " +
                            product.getQuantityInStock() + ", Adjustment: " + dto.getQuantityChanged());
        }

        product.setQuantityInStock(newQuantity);
        productRepository.save(product);

        // Create stock log
        StockLog stockLog = StockLog.builder()
                .product(product)
                .user(user)
                .quantityChanged(dto.getQuantityChanged())
                .changeType(ChangeType.ADJUSTMENT)
                .reason(dto.getReason())
                .build();
        stockLogRepository.save(stockLog);

        return product;
    }

    /**
     * Get inventory summary report with stock levels.
     *
     * @return list of products with their stock information
     */
    @Transactional(readOnly = true)
    public List<Product> getInventorySummaryReport() {
        return productRepository.findAll();
    }

    /**
     * Get the count of products with low stock.
     *
     * @return count of low stock products
     */
    @Transactional(readOnly = true)
    public int getLowStockCount() {
        return productRepository.findLowStockProducts().size();
    }
}
