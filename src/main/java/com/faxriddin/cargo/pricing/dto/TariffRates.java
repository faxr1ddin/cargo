package com.faxriddin.cargo.pricing.dto;

import java.math.BigDecimal;

public record TariffRates(BigDecimal pricePerKg, BigDecimal minBillableWeight, int volumetricDivisor) {
}
