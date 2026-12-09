package com.faxriddin.cargo.truck.dto.request;

import com.faxriddin.cargo.tracking.validation.ValidTrackingNumber;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoadBoxRequest(
        @NotBlank(message = "Trucking number is required") @ValidTrackingNumber @Schema(example = "LBM-09122026-0007-9") String truckingNumber) {
}
