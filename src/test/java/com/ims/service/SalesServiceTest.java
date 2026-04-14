package com.ims.service;

import com.ims.dto.SaleItemDTO;
import com.ims.dto.SaleRequestDTO;
import com.ims.enums.ChangeType;
import com.ims.exception.InsufficientStockException;
import com.ims.model.*;
import com.ims.repository.ProductRepository;
import com.ims.repository.SalesOrderRepository;
import com.ims.repository.StockLogRepository;
import com.ims.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SalesService.
 */
@ExtendWith(MockitoExtension.class)
class SalesServiceTest {

    @Mock
    private SalesOrderRepository salesOrderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StockLogRepository stockLogRepository;

    @InjectMocks
    private SalesService salesService;

    private User testUser;
    private Product testProduct;
    private SalesOrder testSalesOrder;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .userId(1L)
                .username("testuser")
                .email("test@test.com")
                .role(com.ims.enums.Role.STAFF)
                .isActive(true)
                .build();

        testProduct = Product.builder()
                .productId(1L)
                .productName("Test Product")
                .sku("TEST-001")
                .unitPrice(new BigDecimal("50.00"))
                .quantityInStock(100)
                .minStockThreshold(10)
                .isActive(true)
                .build();

        testSalesOrder = SalesOrder.builder()
                .saleId(1L)
                .user(testUser)
                .totalAmount(new BigDecimal("500.00"))
                .saleDate(LocalDateTime.now())
                .status("COMPLETED")
                .build();
    }

    @Test
    void testCreateSale_Success_DeductsStock() {
        SaleItemDTO itemDto = SaleItemDTO.builder()
                .productId(1L)
                .quantity(10)
                .build();

        SaleRequestDTO requestDto = SaleRequestDTO.builder()
                .items(Arrays.asList(itemDto))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(salesOrderRepository.save(any(SalesOrder.class))).thenReturn(testSalesOrder);
        when(stockLogRepository.save(any(StockLog.class))).thenReturn(null);

        SalesOrder result = salesService.createSale(requestDto, "testuser");

        assertNotNull(result);
        assertEquals(90, testProduct.getQuantityInStock()); // 100 - 10 = 90
        verify(productRepository, times(1)).save(testProduct);
        verify(stockLogRepository, times(1)).save(any(StockLog.class));
    }

    @Test
    void testCreateSale_InsufficientStock_ThrowsException() {
        SaleItemDTO itemDto = SaleItemDTO.builder()
                .productId(1L)
                .quantity(150) // More than available (100)
                .build();

        SaleRequestDTO requestDto = SaleRequestDTO.builder()
                .items(Arrays.asList(itemDto))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        assertThrows(InsufficientStockException.class, () -> {
            salesService.createSale(requestDto, "testuser");
        });

        verify(salesOrderRepository, never()).save(any(SalesOrder.class));
        verify(stockLogRepository, never()).save(any(StockLog.class));
    }

    @Test
    void testCreateSale_CalculatesTotalCorrectly() {
        Product product1 = Product.builder()
                .productId(1L)
                .productName("Product 1")
                .sku("P1")
                .unitPrice(new BigDecimal("25.00"))
                .quantityInStock(100)
                .isActive(true)
                .build();

        Product product2 = Product.builder()
                .productId(2L)
                .productName("Product 2")
                .sku("P2")
                .unitPrice(new BigDecimal("75.00"))
                .quantityInStock(100)
                .isActive(true)
                .build();

        SaleItemDTO item1 = SaleItemDTO.builder()
                .productId(1L)
                .quantity(2) // 2 * 25 = 50
                .build();

        SaleItemDTO item2 = SaleItemDTO.builder()
                .productId(2L)
                .quantity(2) // 2 * 75 = 150
                .build();

        SaleRequestDTO requestDto = SaleRequestDTO.builder()
                .items(Arrays.asList(item1, item2))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product2));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(salesOrderRepository.save(any(SalesOrder.class))).thenAnswer(invocation -> {
            SalesOrder order = invocation.getArgument(0);
            order.setSaleId(1L);
            return order;
        });
        when(stockLogRepository.save(any(StockLog.class))).thenReturn(null);

        SalesOrder result = salesService.createSale(requestDto, "testuser");

        assertNotNull(result);
        // Total should be 50 + 150 = 200
        assertEquals(new BigDecimal("200.00"), result.getTotalAmount());
    }

    @Test
    void testGetAllSales_ReturnsAllOrders() {
        when(salesOrderRepository.findAll()).thenReturn(Arrays.asList(testSalesOrder));

        List<SalesOrder> result = salesService.getAllSales();

        assertEquals(1, result.size());
    }
}
