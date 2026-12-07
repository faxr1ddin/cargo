package com.faxriddin.cargo.box.dto;

import com.faxriddin.cargo.box.entity.BoxStatus;

import java.time.Instant;

public record BoxResponse(Long id, String trackingNumber, BoxStatus status, Instant createdAt) {
}
