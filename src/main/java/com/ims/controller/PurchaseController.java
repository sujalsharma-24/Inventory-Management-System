package com.ims.controller;

import com.ims.dto.PurchaseRequestDTO;
import com.ims.model.PurchaseOrder;
import com.ims.service.ProductService;
import com.ims.service.PurchaseService;
import com.ims.service.StockService;
import com.ims.service.SupplierService;
import com.opencsv.CSVWriter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for purchase order operations.
 */
@Controller
@RequestMapping("/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;
    private final ProductService productService;
    private final SupplierService supplierService;
    private final StockService stockService;

    /**
     * List all purchase orders.
     */
    @GetMapping("/")
    public String listPurchases(Model model,
                                @RequestParam(required = false) String startDate,
                                @RequestParam(required = false) String endDate) {
        List<PurchaseOrder> purchases;

        if (startDate != null && endDate != null) {
            java.time.LocalDateTime start = java.time.LocalDateTime.parse(startDate + "T00:00:00");
            java.time.LocalDateTime end = java.time.LocalDateTime.parse(endDate + "T23:59:59");
            purchases = purchaseService.getPurchasesByDateRange(start, end);
        } else {
            purchases = purchaseService.getAllPurchases();
        }

        model.addAttribute("purchases", purchases);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "purchases/list";
    }

    /**
     * Show create purchase form.
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("purchaseRequestDTO", new PurchaseRequestDTO());
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("suppliers", supplierService.getActiveSuppliers());
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "purchases/form";
    }

    /**
     * Create a new purchase order.
     */
    @PostMapping("/save")
    public String createPurchase(@ModelAttribute PurchaseRequestDTO purchaseRequestDTO,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }

        try {
            purchaseService.createPurchase(purchaseRequestDTO, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Purchase completed successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            model.addAttribute("products", productService.getAllProducts());
            model.addAttribute("suppliers", supplierService.getActiveSuppliers());
            return "purchases/form";
        }

        return "redirect:/purchases/";
    }

    /**
     * Get purchase details by ID.
     */
    @GetMapping("/{id}")
    public String getPurchaseDetails(@PathVariable Long id, Model model) {
        PurchaseOrder purchase = purchaseService.getPurchaseById(id);
        model.addAttribute("purchase", purchase);
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "purchases/details";
    }

    /**
     * Export purchases to CSV.
     */
    @GetMapping("/report/export")
    public void exportPurchasesCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=purchases_report_" +
                LocalDate.now().format(DateTimeFormatter.ISO_DATE) + ".csv");

        List<String[]> reportData = purchaseService.generatePurchaseCsvReport();

        CSVWriter writer = new CSVWriter(response.getWriter());
        writer.writeAll(reportData);
        writer.close();
    }
}
