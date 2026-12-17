package com.example.employeemanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authentication result containing a signed JWT access token")
public record AuthResponse(
        @Schema(description = "JWT access token for protected API requests")
        String accessToken,
        @Schema(description = "Authorization scheme to use with the token", example = "Bearer")
        String tokenType,
        @Schema(description = "Token lifetime in seconds", example = "3600")
        long expiresIn,
        @Schema(description = "Authenticated username", example = "jane.reader")
        String username,
        @Schema(description = "Assigned account role", allowableValues = {"USER", "ADMIN"}, example = "USER")
        String role
) {
}