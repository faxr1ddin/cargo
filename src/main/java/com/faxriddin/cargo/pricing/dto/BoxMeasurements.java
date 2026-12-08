package com.faxriddin.cargo.pricing.dto;

import java.math.BigDecimal;

public record BoxMeasurements(BigDecimal weightKg, BigDecimal lengthCm, BigDecimal widthCm, BigDecimal heightCm) {
}
