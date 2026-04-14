package com.ims.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * Data Transfer Object for creating a sales order.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleRequestDTO {

    @NotEmpty(message = "At least one item is required")
    private List<SaleItemDTO> items;
}
