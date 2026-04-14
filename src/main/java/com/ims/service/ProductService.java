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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for product-related business operations.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    /**
     * Get all active products.
     */
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Get a product by ID.
     */
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    }

    /**
     * Get a product by SKU.
     */
    @Transactional(readOnly = true)
    public Product getProductBySku(String sku) {
        return productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "sku", sku));
    }

    /**
     * Create a new product.
     */
    public Product createProduct(ProductDTO dto) {
        // Check for duplicate SKU
        if (productRepository.findBySku(dto.getSku()).isPresent()) {
            throw new DuplicateResourceException("Product", "sku", dto.getSku());
        }

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", dto.getCategoryId()));

        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", dto.getSupplierId()));

        Product product = Product.builder()
                .productName(dto.getProductName())
                .sku(dto.getSku())
                .category(category)
                .supplier(supplier)
                .unitPrice(dto.getUnitPrice())
                .quantityInStock(dto.getQuantityInStock() != null ? dto.getQuantityInStock() : 0)
                .minStockThreshold(dto.getMinStockThreshold() != null ? dto.getMinStockThreshold() : 10)
                .description(dto.getDescription())
                .isActive(true)
                .build();

        return productRepository.save(product);
    }

    /**
     * Update an existing product.
     */
    public Product updateProduct(Long id, ProductDTO dto) {
        Product product = getProductById(id);

        // Check for duplicate SKU if changed
        if (!product.getSku().equals(dto.getSku())) {
            productRepository.findBySku(dto.getSku())
                    .ifPresent(p -> {
                        throw new DuplicateResourceException("Product", "sku", dto.getSku());
                    });
        }

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", dto.getCategoryId()));

        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", "id", dto.getSupplierId()));

        product.setProductName(dto.getProductName());
        product.setSku(dto.getSku());
        product.setCategory(category);
        product.setSupplier(supplier);
        product.setUnitPrice(dto.getUnitPrice());
        product.setQuantityInStock(dto.getQuantityInStock());
        product.setMinStockThreshold(dto.getMinStockThreshold());
        product.setDescription(dto.getDescription());

        return productRepository.save(product);
    }

    /**
     * Soft delete a product (sets isActive to false).
     */
    public void softDeleteProduct(Long id) {
        Product product = getProductById(id);
        product.setIsActive(false);
        productRepository.save(product);
    }

    /**
     * Get all products with low stock (below minimum threshold).
     */
    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }

    /**
     * Search products by name (case-insensitive).
     */
    @Transactional(readOnly = true)
    public List<Product> searchProducts(String query) {
        return productRepository.findByProductNameContainingIgnoreCase(query);
    }

    /**
     * Get all categories.
     */
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
}
