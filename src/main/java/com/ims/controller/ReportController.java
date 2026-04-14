package com.ims.controller;

import com.ims.model.Product;
import com.ims.service.ProductService;
import com.ims.service.PurchaseService;
import com.ims.service.SalesService;
import com.ims.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for report generation and export.
 */
@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final SalesService salesService;
    private final PurchaseService purchaseService;
    private final ProductService productService;
    private final StockService stockService;

    /**
     * Reports dashboard.
     */
    @GetMapping("/")
    public String reportsDashboard(Model model) {
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        model.addAttribute("totalProducts", productService.getAllProducts().size());
        return "reports/index";
    }

    /**
     * Inventory summary report.
     */
    @GetMapping("/inventory")
    public String inventorySummary(Model model) {
        List<Product> inventory = stockService.getInventorySummaryReport();
        model.addAttribute("inventory", inventory);
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "reports/inventory";
    }

    /**
     * Export sales report to CSV.
     */
    @GetMapping("/sales/export")
    public void exportSalesReport(jakarta.servlet.http.HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=sales_report_" +
                LocalDate.now().format(DateTimeFormatter.ISO_DATE) + ".csv");

        com.opencsv.CSVWriter writer = new com.opencsv.CSVWriter(response.getWriter());
        writer.writeAll(salesService.generateSalesCsvReport());
        writer.close();
    }

    /**
     * Export purchases report to CSV.
     */
    @GetMapping("/purchases/export")
    public void exportPurchasesReport(jakarta.servlet.http.HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=purchases_report_" +
                LocalDate.now().format(DateTimeFormatter.ISO_DATE) + ".csv");

        com.opencsv.CSVWriter writer = new com.opencsv.CSVWriter(response.getWriter());
        writer.writeAll(purchaseService.generatePurchaseCsvReport());
        writer.close();
    }
}
