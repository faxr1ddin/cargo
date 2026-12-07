package com.faxriddin.cargo.client.dto;

import com.faxriddin.cargo.route.dto.RouteShortResponse;

import java.time.Instant;

public record ClientResponse(Long id, Long userId, String clientCode, String fullName, String phone, boolean blocked,
                             RouteShortResponse route, Instant createdAt) {
}
