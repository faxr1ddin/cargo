package com.faxriddin.cargo.route.controller;

import com.faxriddin.cargo.common.helpers.PageResponse;
import com.faxriddin.cargo.route.dto.RouteRequest;
import com.faxriddin.cargo.route.dto.RouteResponse;
import com.faxriddin.cargo.route.service.RouteService;
import com.faxriddin.cargo.security.AdminOnly;
import com.faxriddin.cargo.security.StaffOnly;
import com.faxriddin.cargo.warehouse.dto.WarehouseRequest;
import com.faxriddin.cargo.warehouse.dto.WarehouseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@StaffOnly
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/routes")
@Tag(name = "Routes")
public class RouteController {

    private final RouteService routeService;

    @Operation(summary = "List routes")
    @GetMapping
    public PageResponse<RouteResponse> list(@RequestParam(required = false) Boolean active, @Parameter(hidden = true) @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return routeService.list(active, pageable);
    }

    @Operation(summary = "Get Route by ID")
    @GetMapping("/{id}")
    public RouteResponse getRouteById(@PathVariable Long id) {
        return routeService.get(id);
    }

    @AdminOnly
    @Operation(summary = "Add a Route")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RouteResponse create(@Valid @RequestBody RouteRequest request) {
        return routeService.create(request);
    }

    @AdminOnly
    @Operation(summary = "Activate Route")
    @PostMapping("/{id}/activate")
    public RouteResponse activateRoute(@PathVariable Long id) {
        return routeService.active(id);
    }

    @AdminOnly
    @Operation(summary = "Deactivate Route")
    @PostMapping("/{id}/deactivate")
    public RouteResponse deactivateRoute(@PathVariable Long id) {
        return routeService.deactivate(id);
    }
}
