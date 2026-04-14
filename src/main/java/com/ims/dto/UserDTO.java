package com.ims.dto;

import com.ims.enums.Role;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Data Transfer Object for User create/update operations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {

    private Long userId;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be 3-50 characters")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotNull(message = "Role is required")
    private Role role;

    private Boolean isActive;

    // Password is handled separately in create operations
    private String password;
}
