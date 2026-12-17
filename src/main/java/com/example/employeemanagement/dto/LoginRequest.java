package com.example.employeemanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credentials for an existing account")
public record LoginRequest(
        @Schema(description = "Registered username", example = "jane.reader")
        @NotBlank String username,
        @Schema(description = "Account password", example = "secure-password-123")
        @NotBlank String password
) {
}