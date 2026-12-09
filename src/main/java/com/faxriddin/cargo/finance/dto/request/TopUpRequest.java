package com.faxriddin.cargo.finance.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TopUpRequest(
        @NotBlank(message = "Client code is required") @Pattern(regexp = "^[Cc]-[0-9]{1,10}$", message = "Invalid client code") @Schema(example = "C-1001") String clientCode,

        @NotNull(message = "Amount is required") @Positive(message = "Amount must be positive") @Digits(integer = 9, fraction = 2, message = "Amount: at most 2 decimal places") @Schema(example = "100.50") BigDecimal amount,

        @NotBlank(message = "Comment is required") @Size(max = 300, message = "Comment is too long") @Schema(example = "Something something something") String comment,

        @NotBlank(message = "Request id is required") @Size(min = 8, max = 64, message = "Request id must be 8-64 characters") @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Invalid") @Schema(example = "") String requestId) {
}

