package com.faxriddin.cargo.shipment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record ReceiveShipmentRequest(
        @NotBlank(message = "Client Code is required") @Pattern(regexp = "^[Cc]-[0-9]{1,10}$", message = "Invalid client code") @Schema(example = "C-1001") String clientCode,

        @NotNull(message = "Number of boxes is required") @Min(message = "At least 1 box", value = 1) @Max(message = "At most 100 boxes per shipment", value = 100) @Schema(example = "3") Integer boxCount,

        @NotBlank(message = "Category is required") @Size(message = "Category is too long", max = 100) @Schema(example = "Clothes") String category,

        @Size(message = "Comment is too long", max = 500) @Schema(example = "Fragile, handle with care") String comment) {
}