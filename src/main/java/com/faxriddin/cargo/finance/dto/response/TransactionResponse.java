package com.faxriddin.cargo.finance.dto.response;

import com.faxriddin.cargo.common.helpers.CurrencyCode;
import com.faxriddin.cargo.finance.entity.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(Long id, TransactionType type, BigDecimal amount, CurrencyCode currency,
                                  String comment, Long shipmentId, String requestId, String createdBy,
                                  Instant createdAt) {
}
