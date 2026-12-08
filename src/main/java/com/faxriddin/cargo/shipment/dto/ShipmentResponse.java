package com.faxriddin.cargo.shipment.dto;

import com.faxriddin.cargo.box.dto.response.BoxResponse;
import com.faxriddin.cargo.client.dto.response.ClientShortResponse;
import com.faxriddin.cargo.route.dto.response.RouteShortResponse;
import com.faxriddin.cargo.shipment.entity.ShipmentStatus;

import java.time.Instant;
import java.util.List;

public record ShipmentResponse(Long id, ClientShortResponse client, RouteShortResponse route, String category,
                               String comment, int boxCount, ShipmentStatus status, String receivedBy,
                               Instant receivedAt, List<BoxResponse> boxes) {
}