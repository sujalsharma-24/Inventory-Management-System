package com.ims.controller;

import com.ims.dto.SaleRequestDTO;
import com.ims.exception.InsufficientStockException;
import com.ims.model.SalesOrder;
import com.ims.service.ProductService;
import com.ims.service.SalesService;
import com.ims.service.StockService;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for sales order operations.
 */
@Controller
@RequestMapping("/sales")
@RequiredArgsConstructor
public class SalesController {

    private final SalesService salesService;
    private final ProductService productService;
    private final StockService stockService;

    /**
     * List all sales orders.
     */
    @GetMapping("/")
    public String listSales(Model model,
                            @RequestParam(required = false) String startDate,
                            @RequestParam(required = false) String endDate) {
        List<SalesOrder> sales;

        if (startDate != null && endDate != null) {
            LocalDateTime start = LocalDateTime.parse(startDate + "T00:00:00");
            LocalDateTime end = LocalDateTime.parse(endDate + "T23:59:59");
            sales = salesService.getSalesByDateRange(start, end);
        } else {
            sales = salesService.getAllSales();
        }

        model.addAttribute("sales", sales);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "sales/list";
    }

    /**
     * Show create sale form.
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("saleRequestDTO", new SaleRequestDTO());
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "sales/form";
    }

    /**
     * Create a new sales order.
     */
    @PostMapping("/save")
    public String createSale(@ModelAttribute SaleRequestDTO saleRequestDTO,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }

        try {
            salesService.createSale(saleRequestDTO, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Sale completed successfully!");
        } catch (InsufficientStockException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            model.addAttribute("products", productService.getAllProducts());
            return "sales/form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/sales/";
    }

    /**
     * Get sale details by ID.
     */
    @GetMapping("/{id}")
    public String getSaleDetails(@PathVariable Long id, Model model) {
        SalesOrder sale = salesService.getSaleById(id);
        model.addAttribute("sale", sale);
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "sales/details";
    }

    /**
     * Export sales to CSV.
     */
    @GetMapping("/report/export")
    public void exportSalesCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=sales_report_" +
                LocalDate.now().format(DateTimeFormatter.ISO_DATE) + ".csv");

        List<String[]> reportData = salesService.generateSalesCsvReport();

        CSVWriter writer = new CSVWriter(response.getWriter());
        writer.writeAll(reportData);
        writer.close();
    }
}
