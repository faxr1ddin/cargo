package com.faxriddin.cargo.warehouse.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record WarehouseRequest(@NotBlank(message = "Name is required") @Size(max = 100) String name,

                               @NotNull(message = "Country ID can not be null") Long countryId,

                               @NotBlank(message = "Address is required") @Size(max = 255) String address) {
}
