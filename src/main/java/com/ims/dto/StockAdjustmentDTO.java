package com.ims.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Data Transfer Object for manual stock adjustments.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockAdjustmentDTO {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Quantity changed is required")
    private Integer quantityChanged;

    @NotBlank(message = "Reason is required")
    private String reason;
}
