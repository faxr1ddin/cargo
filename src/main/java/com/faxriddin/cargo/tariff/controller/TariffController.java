package com.faxriddin.cargo.tariff.controller;

import com.faxriddin.cargo.security.annotations.AdminOnly;
import com.faxriddin.cargo.security.annotations.StaffOnly;
import com.faxriddin.cargo.tariff.dto.TariffRequest;
import com.faxriddin.cargo.tariff.dto.TariffResponse;
import com.faxriddin.cargo.tariff.service.TariffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@StaffOnly
@RestController
@RequestMapping("/api/routes/{routeId}/tariffs")
@RequiredArgsConstructor
@Tag(name = "Tariffs")
public class TariffController {

    private final TariffService tariffService;

    @GetMapping
    @Operation(summary = "List of tariffs")
    public List<TariffResponse> getAll(@PathVariable Long routeId) {
        return tariffService.history(routeId);
    }

    @AdminOnly
    @PostMapping
    @Operation(summary = "Create a tarif")
    @ResponseStatus(HttpStatus.CREATED)
    public TariffResponse create(@PathVariable Long routeId, @Valid @RequestBody TariffRequest request) {
        return tariffService.create(routeId, request);
    }
}
