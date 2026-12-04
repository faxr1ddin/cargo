package com.faxriddin.cargo.tariff.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TariffResponse(Long id, Long routeId, BigDecimal pricePerKg, BigDecimal minBillableWeight,
                             Integer volumetricDivisor, boolean active, Instant createdAt) {
}
