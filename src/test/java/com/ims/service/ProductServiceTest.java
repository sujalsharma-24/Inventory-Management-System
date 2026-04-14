package com.ims.service;

import com.ims.dto.ProductDTO;
import com.ims.exception.DuplicateResourceException;
import com.ims.exception.ResourceNotFoundException;
import com.ims.model.Category;
import com.ims.model.Product;
import com.ims.model.Supplier;
import com.ims.repository.CategoryRepository;
import com.ims.repository.ProductRepository;
import com.ims.repository.SupplierRepository;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProductService.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private ProductDTO testProductDTO;
    private Category testCategory;
    private Supplier testSupplier;

    @BeforeEach
    void setUp() {
        testCategory = Category.builder()
                .categoryId(1L)
                .categoryName("Electronics")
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
                .category(testCategory)
                .supplier(testSupplier)
                .unitPrice(new BigDecimal("99.99"))
                .quantityInStock(50)
                .minStockThreshold(10)
                .isActive(true)
                .build();

        testProductDTO = ProductDTO.builder()
                .productName("Test Product")
                .sku("TEST-001")
                .categoryId(1L)
                .supplierId(1L)
                .unitPrice(new BigDecimal("99.99"))
                .quantityInStock(50)
                .minStockThreshold(10)
                .build();
    }

    @Test
    void testCreateProduct_Success() {
        when(productRepository.findBySku(anyString())).thenReturn(Optional.empty());
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(testSupplier));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        Product result = productService.createProduct(testProductDTO);

        assertNotNull(result);
        assertEquals("TEST-001", result.getSku());
        assertEquals("Test Product", result.getProductName());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testCreateProduct_DuplicateSku_ThrowsException() {
        when(productRepository.findBySku("TEST-001")).thenReturn(Optional.of(testProduct));

        assertThrows(DuplicateResourceException.class, () -> {
            productService.createProduct(testProductDTO);
        });

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testGetLowStockProducts_ReturnsCorrectList() {
        Product lowStockProduct = Product.builder()
                .productId(2L)
                .productName("Low Stock")
                .sku("LOW-001")
                .quantityInStock(5)
                .minStockThreshold(10)
                .isActive(true)
                .build();

        when(productRepository.findLowStockProducts()).thenReturn(Arrays.asList(lowStockProduct));

        List<Product> result = productService.getLowStockProducts();

        assertEquals(1, result.size());
        assertEquals("Low Stock", result.get(0).getProductName());
        assertTrue(result.get(0).getQuantityInStock() <= result.get(0).getMinStockThreshold());
    }

    @Test
    void testSoftDelete_SetsIsActiveFalse() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        productService.softDeleteProduct(1L);

        assertFalse(testProduct.getIsActive());
        verify(productRepository, times(1)).save(testProduct);
    }

    @Test
    void testGetProductById_NotFound_ThrowsException() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            productService.getProductById(999L);
        });
    }

    @Test
    void testSearchProducts_ReturnsMatchingProducts() {
        when(productRepository.findByProductNameContainingIgnoreCase("test"))
                .thenReturn(Arrays.asList(testProduct));

        List<Product> result = productService.searchProducts("test");

        assertEquals(1, result.size());
        assertEquals("Test Product", result.get(0).getProductName());
    }
}
