package com.faxriddin.cargo.truck.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateTruckRequest(
        @NotNull(message = "Route is required")
        @Schema(example = "1")
        Long routeId,

        @NotBlank(message = "Plate Number is required")
        @Size(max = 20, message = "Plate Number is too long")
        @Schema(example = "60H177HH")
        String plateNumber,

        @NotBlank(message = "Driver name is required")
        @Size(max = 100, message = "Driver name is too long")
        @Schema(example = "Temur Farkhodov")
        String driverName,

        @Positive(message = "Capacity must be positive")
        @Digits(integer = 8, fraction = 2, message = "Capacity at most 2 decimal places")
        @Schema(example = "1000", description = "Optional: the most billable weight the truck can carry")
        BigDecimal capacityKg
) {
}
