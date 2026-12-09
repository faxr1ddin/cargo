package com.faxriddin.cargo.truck.dto.request;

import com.faxriddin.cargo.truck.entity.TruckStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RoadStatusRequest(
        @NotNull(message = "Status is required") @Schema(allowableValues = {"CUSTOMS, DELAYED, IN_TRANSIT"}) TruckStatus status,

        @Size(max = 500, message = "Reason is too long") @Schema(example = "Long queue at the border", description = "Required for DELAYED") String reason) {
}
