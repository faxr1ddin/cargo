package com.faxriddin.cargo.pricing.dto;

import java.math.BigDecimal;

public record PriceResult(BigDecimal volumetricWeightKg, BigDecimal billableWeightKg, BigDecimal pricePerKg,
                          BigDecimal amount) {
}
