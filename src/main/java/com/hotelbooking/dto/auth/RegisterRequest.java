
package com.hotelbooking.dto.auth;

import com.hotelbooking.entity.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Pattern(regexp = "\\d{10}") String phone,
        @NotBlank @Size(min = 8, max = 72) String password,
        Role role
) {}
