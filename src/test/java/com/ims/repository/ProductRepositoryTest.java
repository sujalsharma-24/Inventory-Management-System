package com.ims.repository;

import com.ims.model.Product;
import com.ims.model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Slice tests for ProductRepository.
 */
@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository productRepository;

    private Category testCategory;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testCategory = Category.builder()
                .categoryName("Electronics")
                .description("Electronic devices")
                .build();
        entityManager.persist(testCategory);

        testProduct = Product.builder()
                .productName("Test Product")
                .sku("TEST-001")
                .category(testCategory)
                .unitPrice(new BigDecimal("99.99"))
                .quantityInStock(50)
                .minStockThreshold(10)
                .isActive(true)
                .build();
        entityManager.persist(testProduct);

        entityManager.flush();
    }

    @Test
    void testFindBySku_ReturnsProduct() {
        Optional<Product> result = productRepository.findBySku("TEST-001");

        assertTrue(result.isPresent());
        assertEquals("Test Product", result.get().getProductName());
    }

    @Test
    void testFindBySku_NotFound() {
        Optional<Product> result = productRepository.findBySku("NONEXISTENT");

        assertFalse(result.isPresent());
    }

    @Test
    void testFindLowStockProducts_Query() {
        // Create low stock product
        Product lowStockProduct = Product.builder()
                .productName("Low Stock")
                .sku("LOW-001")
                .category(testCategory)
                .unitPrice(new BigDecimal("49.99"))
                .quantityInStock(5) // Below threshold of 10
                .minStockThreshold(10)
                .isActive(true)
                .build();
        entityManager.persist(lowStockProduct);
        entityManager.flush();

        List<Product> result = productRepository.findLowStockProducts();

        assertEquals(1, result.size());
        assertEquals("Low Stock", result.get(0).getProductName());
    }

    @Test
    void testFindByProductNameContainingIgnoreCase() {
        List<Product> result = productRepository.findByProductNameContainingIgnoreCase("test");

        assertEquals(1, result.size());
        assertEquals("Test Product", result.get(0).getProductName());
    }

    @Test
    void testFindByCategory() {
        List<Product> result = productRepository.findByCategory(testCategory);

        assertEquals(1, result.size());
        assertEquals("Test Product", result.get(0).getProductName());
    }
}
