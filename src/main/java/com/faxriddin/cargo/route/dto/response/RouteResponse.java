package com.faxriddin.cargo.route.dto.response;

import com.faxriddin.cargo.common.helpers.CurrencyCode;
import com.faxriddin.cargo.tariff.dto.TariffResponse;
import com.faxriddin.cargo.warehouse.dto.response.WarehouseShortResponse;

import java.time.Instant;

public record RouteResponse(Long id, WarehouseShortResponse fromWarehouse, WarehouseShortResponse toWarehouse,
                            CurrencyCode currency, boolean active, Instant createdAt, TariffResponse activeTariff) {
    public RouteResponse withActiveTariff(TariffResponse tariff) {
        return new RouteResponse(id, fromWarehouse, toWarehouse, currency, active, createdAt, tariff);
    }
}
