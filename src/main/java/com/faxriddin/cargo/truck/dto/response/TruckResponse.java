package com.faxriddin.cargo.truck.dto.response;

import com.faxriddin.cargo.box.dto.response.BoxResponse;
import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.route.dto.response.RouteShortResponse;
import com.faxriddin.cargo.truck.entity.TruckStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record TruckResponse(Long id, RouteShortResponse route, String plateNumber, String driverName,
                            BigDecimal capacityKg, TruckStatus status, Instant departedAt, String delayReason,
                            BigDecimal loadedWeightKg, List<BoxResponse> boxes) {
}