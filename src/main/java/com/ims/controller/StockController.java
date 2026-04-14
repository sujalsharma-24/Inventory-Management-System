
package com.ims.controller;

import com.ims.dto.StockAdjustmentDTO;
import com.ims.model.Product;
import com.ims.model.StockLog;
import com.ims.service.ProductService;
import com.ims.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller for stock management and alerts.
 */
@Controller
@RequestMapping("/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;
    private final ProductService productService;

    /**
     * Show low stock alerts page.
     */
    @GetMapping("/alerts")
    public String lowStockAlerts(Model model) {
        List<Product> lowStockProducts = stockService.getLowStockAlerts();
        model.addAttribute("lowStockProducts", lowStockProducts);
        model.addAttribute("lowStockCount", lowStockProducts.size());
        return "stock/alerts";
    }

    /**
     * Show stock history for a product.
     */
    @GetMapping("/history/{productId}")
    public String stockHistory(@PathVariable Long productId, Model model) {
        Product product = productService.getProductById(productId);
        List<StockLog> history = stockService.getStockHistory(productId);
        model.addAttribute("product", product);
        model.addAttribute("history", history);
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "stock/history";
    }

    /**
     * Show stock adjustment form.
     */
    @GetMapping("/adjust")
    public String showAdjustmentForm(Model model) {
        model.addAttribute("stockAdjustmentDTO", new StockAdjustmentDTO());
        return "stock/adjust";
    }

    /**
     * Perform manual stock adjustment.
     */
    @PostMapping("/adjust")
    public String adjustStock(@Valid @ModelAttribute StockAdjustmentDTO stockAdjustmentDTO,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        if (authentication == null) {
            return "redirect:/login";
        }

        try {
            stockService.manualStockAdjustment(stockAdjustmentDTO, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Stock adjusted successfully! New quantity: " +
                            productService.getProductById(stockAdjustmentDTO.getProductId()).getQuantityInStock());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/stock/alerts";
    }
}
