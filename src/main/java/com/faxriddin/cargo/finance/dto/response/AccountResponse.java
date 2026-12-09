package com.faxriddin.cargo.finance.dto.response;

import com.faxriddin.cargo.common.helpers.CurrencyCode;

import java.math.BigDecimal;

public record AccountResponse(Long clientId, String clientCode, CurrencyCode currency, BigDecimal balance) {
}
