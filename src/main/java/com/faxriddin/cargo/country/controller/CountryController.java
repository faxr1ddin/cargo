package com.faxriddin.cargo.country.controller;

import com.faxriddin.cargo.country.dto.CountryRequest;
import com.faxriddin.cargo.country.dto.CountryResponse;
import com.faxriddin.cargo.country.service.CountryService;
import com.faxriddin.cargo.security.annotations.AdminOnly;
import com.faxriddin.cargo.security.annotations.StaffOnly;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/countries")
@RequiredArgsConstructor
@StaffOnly
@Tag(name = "Countries")
public class CountryController {

    private final CountryService countryService;

    @Operation(summary = "Get all countries")
    @GetMapping
    public List<CountryResponse> getAll() {
        return countryService.list();
    }

    @AdminOnly
    @Operation(summary = "Add a country")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CountryResponse create(@Valid @RequestBody CountryRequest request) {
        return countryService.create(request);
    }
}
