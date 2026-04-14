package com.ims.controller;

import com.ims.dto.SupplierDTO;
import com.ims.model.Supplier;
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
 * Controller for supplier management operations.
 */
@Controller
@RequestMapping("/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;
    private final StockService stockService;

    /**
     * List all suppliers.
     */
    @GetMapping("/")
    public String listSuppliers(Model model) {
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        model.addAttribute("suppliers", suppliers);
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "suppliers/list";
    }

    /**
     * Show create supplier form.
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("supplierDTO", new SupplierDTO());
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "suppliers/form";
    }

    /**
     * Create a new supplier.
     */
    @PostMapping("/save")
    public String createSupplier(@Valid @ModelAttribute SupplierDTO supplierDTO,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (result.hasErrors()) {
            return "suppliers/form";
        }

        try {
            supplierService.createSupplier(supplierDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Supplier created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/suppliers/";
    }

    /**
     * Show edit supplier form.
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Supplier supplier = supplierService.getSupplierById(id);
        SupplierDTO dto = SupplierDTO.builder()
                .supplierId(supplier.getSupplierId())
                .supplierName(supplier.getSupplierName())
                .contactPerson(supplier.getContactPerson())
                .phone(supplier.getPhone())
                .email(supplier.getEmail())
                .address(supplier.getAddress())
                .isActive(supplier.getIsActive())
                .build();

        model.addAttribute("supplierDTO", dto);
        model.addAttribute("lowStockCount", stockService.getLowStockCount());
        return "suppliers/form";
    }

    /**
     * Update an existing supplier.
     */
    @PostMapping("/update/{id}")
    public String updateSupplier(@PathVariable Long id,
                                 @Valid @ModelAttribute SupplierDTO supplierDTO,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (result.hasErrors()) {
            return "suppliers/form";
        }

        try {
            supplierService.updateSupplier(id, supplierDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Supplier updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/suppliers/";
    }

    /**
     * Soft delete (deactivate) a supplier.
     */
    @PostMapping("/delete/{id}")
    public String deleteSupplier(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            supplierService.deactivateSupplier(id);
            redirectAttributes.addFlashAttribute("successMessage", "Supplier deactivated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/suppliers/";
    }
}
