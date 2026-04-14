package com.ims.repository;

import com.ims.model.Product;
import com.ims.model.Category;
import com.ims.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Product entity operations.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find a product by its SKU.
     */
    Optional<Product> findBySku(String sku);

    /**
     * Find all products in a specific category.
     */
    List<Product> findByCategory(Category category);

    /**
     * Find all products from a specific supplier.
     */
    List<Product> findBySupplier(Supplier supplier);

    /**
     * Find all products that are low on stock (quantity below minimum threshold).
     */
    @Query("SELECT p FROM Product p WHERE p.quantityInStock <= p.minStockThreshold AND p.isActive = true")
    List<Product> findLowStockProducts();

    /**
     * Search products by name (case-insensitive).
     */
    List<Product> findByProductNameContainingIgnoreCase(String query);
}
