package com.ims.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Data Transfer Object for Supplier create/update operations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierDTO {

    private Long supplierId;

    @NotBlank(message = "Supplier name is required")
    private String supplierName;

    private String contactPerson;

    @Pattern(regexp = "^$|^[0-9]{10,15}$", message = "Phone must be 10-15 digits")
    private String phone;

    @Email(message = "Invalid email format")
    private String email;

    private String address;

    private Boolean isActive;
}
