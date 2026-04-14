package com.ims.service;

import com.ims.dto.StockAdjustmentDTO;
import com.ims.enums.ChangeType;
import com.ims.model.Product;
import com.ims.model.StockLog;
import com.ims.model.User;
import com.ims.repository.ProductRepository;
import com.ims.repository.StockLogRepository;
import com.ims.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for StockService.
 */
@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockLogRepository stockLogRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private StockService stockService;

    private User testUser;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .userId(1L)
                .username("testuser")
                .role(com.ims.enums.Role.MANAGER)
                .isActive(true)
                .build();

        testProduct = Product.builder()
                .productId(1L)
                .productName("Test Product")
                .sku("TEST-001")
                .unitPrice(new BigDecimal("50.00"))
                .quantityInStock(50)
                .minStockThreshold(10)
                .isActive(true)
                .build();
    }

    @Test
    void testGetLowStockAlerts_ReturnsLowStockProducts() {
        Product lowStockProduct = Product.builder()
                .productId(2L)
                .productName("Low Stock")
                .sku("LOW-001")
                .quantityInStock(5)
                .minStockThreshold(10)
                .isActive(true)
                .build();

        when(productRepository.findLowStockProducts())
                .thenReturn(Arrays.asList(lowStockProduct));

        List<Product> result = stockService.getLowStockAlerts();

        assertEquals(1, result.size());
        assertTrue(result.get(0).getQuantityInStock() <= result.get(0).getMinStockThreshold());
    }

    @Test
    void testManualAdjustment_UpdatesStockAndLogsChange() {
        StockAdjustmentDTO adjustmentDto = StockAdjustmentDTO.builder()
                .productId(1L)
                .quantityChanged(-15)
                .reason("Inventory correction")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(stockLogRepository.save(any(StockLog.class))).thenReturn(null);

        Product result = stockService.manualStockAdjustment(adjustmentDto, "testuser");

        assertEquals(35, result.getQuantityInStock()); // 50 - 15 = 35
        verify(stockLogRepository, times(1)).save(any(StockLog.class));
    }

    @Test
    void testManualAdjustment_NegativeResult_ThrowsException() {
        StockAdjustmentDTO adjustmentDto = StockAdjustmentDTO.builder()
                .productId(1L)
                .quantityChanged(-60) // Would result in -10
                .reason("Invalid correction")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        assertThrows(IllegalArgumentException.class, () -> {
            stockService.manualStockAdjustment(adjustmentDto, "testuser");
        });

        verify(stockLogRepository, never()).save(any(StockLog.class));
    }

    @Test
    void testGetStockHistory_ReturnsLogsForProduct() {
        StockLog log1 = StockLog.builder()
                .logId(1L)
                .product(testProduct)
                .user(testUser)
                .quantityChanged(10)
                .changeType(ChangeType.PURCHASE)
                .reason("Purchase Order")
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(stockLogRepository.findByProduct(testProduct)).thenReturn(Arrays.asList(log1));

        List<StockLog> result = stockService.getStockHistory(1L);

        assertEquals(1, result.size());
        assertEquals(ChangeType.PURCHASE, result.get(0).getChangeType());
    }
}
