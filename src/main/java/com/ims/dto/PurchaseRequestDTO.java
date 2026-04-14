package com.ims.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * Data Transfer Object for creating a purchase order.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseRequestDTO {

    @NotNull(message = "Supplier ID is required")
    private Long supplierId;

    @NotEmpty(message = "At least one item is required")
    private List<PurchaseItemDTO> items;
}
