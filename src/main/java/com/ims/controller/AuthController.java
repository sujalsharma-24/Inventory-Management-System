package com.ims.controller;

import com.ims.model.SalesOrder;
import com.ims.model.PurchaseOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.ims.service.ProductService;
import com.ims.service.SalesService;
import com.ims.service.StockService;
import com.ims.service.SupplierService;
import com.ims.service.PurchaseService;

/**
 * Controller for authentication and dashboard pages.
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final ProductService productService;
    private final SalesService salesService;
    private final PurchaseService purchaseService;
    private final StockService stockService;
    private final SupplierService supplierService;

    /**
     * Show login page.
     */
    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    /**
     * Dashboard with KPI cards.
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String username = authentication.getName();

        // KPI Cards
        int totalProducts = productService.getAllProducts().size();
        int lowStockCount = stockService.getLowStockCount();
        BigDecimal todaySales = salesService.getTotalSalesForDate(LocalDate.now());
        int activeSuppliers = supplierService.getActiveSuppliers().size();

        // Calculate total inventory value
        BigDecimal totalInventoryValue = productService.getAllProducts().stream()
                .map(p -> p.getUnitPrice().multiply(BigDecimal.valueOf(p.getQuantityInStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate low stock value (products below threshold)
        BigDecimal lowStockValue = productService.getLowStockProducts().stream()
                .map(p -> p.getUnitPrice().multiply(BigDecimal.valueOf(p.getMinStockThreshold() - p.getQuantityInStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Recent Transactions (last 5 sales, newest first)
        List<SalesOrder> recentSales = salesService.getAllSales()
                .stream()
                .sorted(Comparator.comparing(SalesOrder::getSaleDate).reversed())
                .limit(5)
                .collect(Collectors.toList());

        // Recent Purchases (last 5)
        List<PurchaseOrder> recentPurchases = purchaseService.getAllPurchases()
                .stream()
                .sorted(Comparator.comparing(PurchaseOrder::getPurchaseDate).reversed())
                .limit(5)
                .collect(Collectors.toList());

        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("lowStockCount", lowStockCount);
        model.addAttribute("todaySales", todaySales != null ? todaySales : BigDecimal.ZERO);
        model.addAttribute("activeSuppliers", activeSuppliers);
        model.addAttribute("totalInventoryValue", totalInventoryValue);
        model.addAttribute("lowStockValue", lowStockValue);
        model.addAttribute("recentSales", recentSales);
        model.addAttribute("recentPurchases", recentPurchases);
        model.addAttribute("username", username);

        return "dashboard/index";
    }

    /**
     * Handle logout success.
     */
    @GetMapping("/logout")
    public String logout() {
        return "redirect:/login?logout";
    }
}
