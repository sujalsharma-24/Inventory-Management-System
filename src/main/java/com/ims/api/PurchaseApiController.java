package com.ims.api;

import com.ims.dto.PurchaseRequestDTO;
import com.ims.model.PurchaseOrder;
import com.ims.service.PurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseApiController {

    private final PurchaseService purchaseService;

    @GetMapping
    public ResponseEntity<List<PurchaseOrder>> getAllPurchases() {
        return ResponseEntity.ok(purchaseService.getAllPurchases());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseOrder> getPurchase(@PathVariable Long id) {
        return ResponseEntity.ok(purchaseService.getPurchaseById(id));
    }

    @PostMapping
    public ResponseEntity<PurchaseOrder> createPurchase(@RequestBody PurchaseRequestDTO dto) {
        PurchaseOrder created = purchaseService.createPurchase(dto, "api-user");
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<PurchaseOrder>> getPurchasesByDateRange(
            @RequestParam String startDate, @RequestParam String endDate) {
        return ResponseEntity.ok(purchaseService.getPurchasesByDateRange(
                java.time.LocalDateTime.parse(startDate + "T00:00:00"), 
                java.time.LocalDateTime.parse(endDate + "T23:59:59")));
    }
}