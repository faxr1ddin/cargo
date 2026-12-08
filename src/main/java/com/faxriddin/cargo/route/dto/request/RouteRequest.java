package com.faxriddin.cargo.route.dto.request;

import com.faxriddin.cargo.common.helpers.CurrencyCode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record RouteRequest(@NotNull(message = "From warehouse is required") @Schema(example = "1") Long fromWarehouseId,

                           @NotNull(message = "To warehouse is required") @Schema(example = "2") Long toWarehouseId,

                           @NotNull(message = "Currency Code is required") @Schema(example = "USD") CurrencyCode currency) {
}
