package com.faxriddin.cargo.box.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MeasureBoxRequest(
        @NotNull(message = "Weight is required") @Positive(message = "Weight must be positive") @DecimalMax(value = "1000", message = "Weight cannot exceed 1000 kg") @Digits(integer = 4, fraction = 3, message = "Weight: at most 3 decimal places") @Schema(example = "12.31") BigDecimal weightKg,

        @NotNull(message = "Length is required") @Positive(message = "Length must be positive") @DecimalMax(value = "400", message = "Length cannot exceed 400 cm") @Digits(integer = 3, fraction = 2, message = "Length: at most 2 decimal places") @Schema(example = "40") BigDecimal lengthCm,

        @NotNull(message = "Width is required") @Positive(message = "Width must be positive") @DecimalMax(value = "400", message = "Width cannot exceed 400 cm") @Digits(integer = 3, fraction = 2, message = "Width: at most 2 decimal places") @Schema(example = "30") BigDecimal widthCm,

        @NotNull(message = "Height is required") @Positive(message = "Height must be positive") @DecimalMax(value = "400", message = "Height cannot exceed 400 cm") @Digits(integer = 3, fraction = 2, message = "Height: at most 2 decimal places") @Schema(example = "20") BigDecimal heightCm) {
}
