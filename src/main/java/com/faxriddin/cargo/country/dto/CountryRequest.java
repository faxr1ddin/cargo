package com.faxriddin.cargo.country.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CountryRequest(@NotBlank(message = "Name is required") @Size(max = 100) String name,

                             @NotBlank(message = "ISO Code is required") @Pattern(regexp = "^[A-Z]{2}$") String isoCode) {
}
