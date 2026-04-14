package com.ims.api;

import com.ims.dto.SaleRequestDTO;
import com.ims.model.SalesOrder;
import com.ims.service.SalesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SalesApiController {

    private final SalesService salesService;

    @GetMapping
    public ResponseEntity<List<SalesOrder>> getAllSales() {
        return ResponseEntity.ok(salesService.getAllSales());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalesOrder> getSale(@PathVariable Long id) {
        return ResponseEntity.ok(salesService.getSaleById(id));
    }

    @PostMapping
    public ResponseEntity<SalesOrder> createSale(@RequestBody SaleRequestDTO dto) {
        SalesOrder created = salesService.createSale(dto, "api-user");
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<SalesOrder>> getSalesByDateRange(
            @RequestParam String startDate, @RequestParam String endDate) {
        return ResponseEntity.ok(salesService.getSalesByDateRange(
                java.time.LocalDateTime.parse(startDate + "T00:00:00"), 
                java.time.LocalDateTime.parse(endDate + "T23:59:59")));
    }
}