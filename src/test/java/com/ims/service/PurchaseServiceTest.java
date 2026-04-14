package com.ims.service;

import com.ims.dto.PurchaseItemDTO;
import com.ims.dto.PurchaseRequestDTO;
import com.ims.enums.ChangeType;
import com.ims.model.*;
import com.ims.repository.ProductRepository;
import com.ims.repository.PurchaseOrderRepository;
import com.ims.repository.StockLogRepository;
import com.ims.repository.SupplierRepository;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PurchaseService.
 */
@ExtendWith(MockitoExtension.class)
class PurchaseServiceTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StockLogRepository stockLogRepository;

    @InjectMocks
    private PurchaseService purchaseService;

    private User testUser;
    private Supplier testSupplier;
    private Product testProduct;
    private PurchaseOrder testPurchaseOrder;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .userId(1L)
                .username("testuser")
                .role(com.ims.enums.Role.STAFF)
                .isActive(true)
                .build();

        testSupplier = Supplier.builder()
                .supplierId(1L)
                .supplierName("Test Supplier")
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

        testPurchaseOrder = PurchaseOrder.builder()
                .purchaseId(1L)
                .supplier(testSupplier)
                .user(testUser)
                .totalCost(new BigDecimal("500.00"))
                .purchaseDate(LocalDateTime.now())
                .status("COMPLETED")
                .build();
    }

    @Test
    void testCreatePurchase_Success_AddsStock() {
        PurchaseItemDTO itemDto = PurchaseItemDTO.builder()
                .productId(1L)
                .quantity(20)
                .unitCost(new BigDecimal("40.00"))
                .build();

        PurchaseRequestDTO requestDto = PurchaseRequestDTO.builder()
                .supplierId(1L)
                .items(Arrays.asList(itemDto))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(testSupplier));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(purchaseOrderRepository.save(any(PurchaseOrder.class))).thenReturn(testPurchaseOrder);
        when(stockLogRepository.save(any(StockLog.class))).thenReturn(null);

        PurchaseOrder result = purchaseService.createPurchase(requestDto, "testuser");

        assertNotNull(result);
        assertEquals(70, testProduct.getQuantityInStock()); // 50 + 20 = 70
        verify(productRepository, times(1)).save(testProduct);
        verify(stockLogRepository, times(1)).save(any(StockLog.class));
    }

    @Test
    void testCreatePurchase_UpdatesStockLog() {
        PurchaseItemDTO itemDto = PurchaseItemDTO.builder()
                .productId(1L)
                .quantity(10)
                .unitCost(new BigDecimal("40.00"))
                .build();

        PurchaseRequestDTO requestDto = PurchaseRequestDTO.builder()
                .supplierId(1L)
                .items(Arrays.asList(itemDto))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(testSupplier));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(purchaseOrderRepository.save(any(PurchaseOrder.class))).thenReturn(testPurchaseOrder);
        when(stockLogRepository.save(any(StockLog.class))).thenReturn(null);

        purchaseService.createPurchase(requestDto, "testuser");

        verify(stockLogRepository, times(1)).save(any(StockLog.class));
    }
}
