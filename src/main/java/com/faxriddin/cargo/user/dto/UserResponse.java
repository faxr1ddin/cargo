package com.faxriddin.cargo.user.dto;

import com.faxriddin.cargo.user.entity.Role;
import com.faxriddin.cargo.warehouse.dto.WarehouseShortResponse;

import java.time.Instant;
import java.util.List;

public record UserResponse(Long id, String username, String fullName, Role role, boolean blocked,
                           List<WarehouseShortResponse> warehouses, Instant createdAt) {
}
