package com.faxriddin.cargo.box.dto.response;

import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.warehouse.dto.response.WarehouseShortResponse;

import java.time.Instant;

public record BoxResponse(Long id, String trackingNumber, BoxStatus status, WarehouseShortResponse currentWarehouse,
                          MeasurementResponse measurement) {
}
