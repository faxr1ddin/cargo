package com.faxriddin.cargo.warehouse.dto.response;

import com.faxriddin.cargo.country.dto.CountryResponse;

import java.time.Instant;

public record WarehouseResponse(Long id, String name, CountryResponse country, String address, boolean active,
                                Instant createdAt) {
}
