package com.faxriddin.cargo.warehouse.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record AssignWarehousesRequest(
        @NotEmpty(message = "At least one warehouse is required")
        Set<@NotNull Long> warehouseIds
) {
}
