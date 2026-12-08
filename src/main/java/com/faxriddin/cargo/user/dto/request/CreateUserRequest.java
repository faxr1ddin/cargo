package com.faxriddin.cargo.user.dto.request;

import com.faxriddin.cargo.user.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CreateUserRequest(
        @NotBlank(message = "Username is required") @Pattern(regexp = "^[a-z0-9._-]{3,50}$", message = "Username must be 3-50 characters: lowercase letters, digits, dot, underscore or hyphen") @Schema(example = "manager.tashkent") String username,

        @NotBlank(message = "Password is required") @Size(min = 8, max = 72, message = "Password must be 8-72 characters") @Schema(example = "Manager123!") String password,

        @NotBlank(message = "Full name is required") @Size(max = 150, message = "Full name is too long") @Schema(example = "Farkhodov Temur") String fullName,

        @NotNull(message = "Role is required") @Schema(example = "MANAGER", allowableValues = {"MANAGER", "CASHIER"}) Role role,

        @Schema(description = "Required for MANAGER, must be empty for CASHIER", example = "[1]") Set<@NotNull Long> warehouseIds) {
}
