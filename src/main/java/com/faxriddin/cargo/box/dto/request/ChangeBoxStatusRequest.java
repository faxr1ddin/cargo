package com.faxriddin.cargo.box.dto.request;

import com.faxriddin.cargo.box.entity.BoxStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangeBoxStatusRequest(@NotNull(message = "Status can not be null") BoxStatus status,
                                     @Size(message = "Comment is too long", max = 500) @Schema(example = "Fragile, handle with care") String comment) {
}
