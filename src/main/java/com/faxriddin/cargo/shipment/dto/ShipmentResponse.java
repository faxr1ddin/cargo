package com.faxriddin.cargo.shipment.dto;

import com.faxriddin.cargo.box.dto.response.BoxResponse;

import java.time.Instant;
import java.util.List;

public record ShipmentResponse(Long id, String clientCode, String clientName, String category, String comment,
                               int boxCount, List<BoxResponse> boxes, Instant createdAt) {
}
