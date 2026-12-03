package com.faxriddin.cargo.common.error;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        int status,
        String code,
        String message,
        List<FieldErrorItem> fieldErrors,
        String path,
        Instant timestamp
) {
    public record FieldErrorItem(String item, String message) {
    }
}
