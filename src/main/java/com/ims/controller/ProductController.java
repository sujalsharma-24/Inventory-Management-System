package com.ims.controller;

import com.ims.dto.ProductDTO;
import com.ims.model.Product;
import com.ims.service.ProductService;
import com.ims.service.StockService;
import com.ims.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller for product management operations.
 */
@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final StockService stockService;
    private final SupplierService supplierService;

    /**
     * List all products.
     */
    @GetMapping("/")
    public String listProducts(Model model) {
        List<Product> products = productService.getAllProducts();
        int lowStockCount = stockService.getLowStockCount();
        model.addAttribute("products", products);
        model.addAttribute("lowStockCount", lowStockCount);
        return "products/list";
    }

    /**
     * Show create product form.
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("productDTO", new ProductDTO());
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("suppliers", supplierService.getActiveSuppliers());
        return "products/form";
    }

    /**
     * Create a new product.
     */
    @PostMapping("/save")
    public String createProduct(@Valid @ModelAttribute ProductDTO productDTO,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", productService.getAllCategories());
            model.addAttribute("suppliers", supplierService.getActiveSuppliers());
            return "products/form";
        }

        try {
            productService.createProduct(productDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Product created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/products/";
    }

    /**
     * Show edit product form.
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        ProductDTO dto = ProductDTO.builder()
                .productId(product.getProductId())
                .productName(product.getProductName())
                .sku(product.getSku())
                .categoryId(product.getCategory().getCategoryId())
                .supplierId(product.getSupplier().getSupplierId())
                .unitPrice(product.getUnitPrice())
                .quantityInStock(product.getQuantityInStock())
                .minStockThreshold(product.getMinStockThreshold())
                .description(product.getDescription())
                .isActive(product.getIsActive())
                .build();

        model.addAttribute("productDTO", dto);
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("suppliers", supplierService.getActiveSuppliers());
        return "products/form";
    }

    /**
     * Update an existing product.
     */
    @PostMapping("/update/{id}")
    public String updateProduct(@PathVariable Long id,
                                @Valid @ModelAttribute ProductDTO productDTO,
                                BindingResult result,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", productService.getAllCategories());
            return "products/form";
        }

        try {
            productService.updateProduct(id, productDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Product updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/products/";
    }

    /**
     * Soft delete a product.
     */
    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.softDeleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage", "Product deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/products/";
    }

    /**
     * Search products by name.
     */
    @GetMapping("/search")
    public String searchProducts(@RequestParam String q, Model model) {
        List<Product> products = productService.searchProducts(q);
        model.addAttribute("products", products);
        model.addAttribute("searchQuery", q);
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "products/list";
    }
}
