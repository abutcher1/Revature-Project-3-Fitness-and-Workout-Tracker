package com.revature.fitness.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank
        @Size(min = 3, max = 50)
        @Pattern(regexp = "^[A-Za-z0-9_.-]+$", message = "may only contain letters, numbers, '.', '_' and '-'")
        String username,

        // Optional; blank is treated as no email.
        @Email @Size(max = 255) String email,

        @NotBlank @Size(min = 8, max = 72) String password) {
}
