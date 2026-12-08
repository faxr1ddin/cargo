package com.faxriddin.cargo.client.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterClientRequest(
        @NotBlank(message = "Full name is required") @Size(max = 150, message = "Full name is too long") @Schema(example = "Farhodov Temur") String fullName,

        @NotBlank(message = "Phone number is required") @Size(max = 30, message = "Phone number is too long") @Pattern(regexp = "^[0-9+()\\s-]+$", message = "Phone may contain only digits, spaces, +, - and parentheses") @Schema(example = "+998 90 123 45 67") String phoneNumber,

        @NotNull(message = "Route is required") @Schema(example = "1") Long routeId) {
}
