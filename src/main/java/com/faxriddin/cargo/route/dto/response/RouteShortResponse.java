package com.faxriddin.cargo.route.dto.response;

import com.faxriddin.cargo.common.helpers.CurrencyCode;
import com.faxriddin.cargo.warehouse.dto.response.WarehouseShortResponse;

public record RouteShortResponse(Long id, WarehouseShortResponse fromWarehouse, WarehouseShortResponse toWarehouse,
                                 CurrencyCode currency) {
}
