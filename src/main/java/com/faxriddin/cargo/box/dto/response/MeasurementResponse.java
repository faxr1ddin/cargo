package com.faxriddin.cargo.box.dto.response;

import com.faxriddin.cargo.common.helpers.CurrencyCode;

import java.math.BigDecimal;
import java.time.Instant;

public record MeasurementResponse(BigDecimal weightKg, BigDecimal lengthCm, BigDecimal widthCm, BigDecimal heightCm,
                                  BigDecimal volumetricWeightKg, BigDecimal billableWeightKg, BigDecimal pricePerKg,
                                  BigDecimal amount, CurrencyCode currency, String measuredBy, Instant measuredAt) {
}
