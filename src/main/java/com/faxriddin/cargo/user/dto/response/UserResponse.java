package com.faxriddin.cargo.user.dto.response;

import com.faxriddin.cargo.user.entity.Role;
import com.faxriddin.cargo.warehouse.dto.response.WarehouseShortResponse;

import java.time.Instant;
import java.util.List;

public record UserResponse(Long id, String username, String fullName, Role role, boolean blocked,
                           List<WarehouseShortResponse> warehouses, Instant createdAt) {
}
