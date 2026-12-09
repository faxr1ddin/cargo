package com.faxriddin.cargo.box.dto.response;

import com.faxriddin.cargo.box.entity.BoxStatus;

import java.time.Instant;

public record HistoryEntryResponse(Long id, String truckingNumber, BoxStatus fromStatus, BoxStatus toStatus,
                                   String changedBy, Instant changedAt, String comment, Long truckId) {
}
