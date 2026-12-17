package com.example.employeemanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Credentials for creating a regular USER account")
public record RegisterRequest(
        @NotBlank
        @Size(min = 3, max = 50)
        @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Username may contain letters, numbers, dots, underscores, and hyphens")
        @Schema(description = "Unique username; 3–50 characters using letters, numbers, dots, underscores, or hyphens",
                example = "jane.reader")
        String username,

        @NotBlank
        @Size(min = 8, max = 72)
        @Schema(description = "Password between 8 and 72 characters", example = "secure-password-123")
        String password
) {
}