package com.faxriddin.cargo.tariff.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TariffRequest(
        @NotNull(message = "Price per kg is required") @Positive(message = "Price per kg must be positive") @Digits(integer = 10, fraction = 2, message = "Price per kg: at most 2 decimal places") @Schema(example = "3.50") BigDecimal pricePerKg,

        @NotNull(message = "Min Billable Weight is required") @Positive(message = "Min Billable Weight must be positive") @Digits(integer = 6, fraction = 2, message = "Min Billable Weight: at most 2 decimal places") @Schema(example = "0.50") BigDecimal minBillableWeight,

        @NotNull(message = "Volumetric Divisor is required") @Positive(message = "Volumetric Divisor must be positive") @Max(value = 100000, message = "Volumetric Divisor is too large") @Schema(example = "5000") Integer volumetricDivisor) {
}