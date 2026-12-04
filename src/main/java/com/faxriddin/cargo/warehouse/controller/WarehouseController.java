package com.faxriddin.cargo.warehouse.controller;

import com.faxriddin.cargo.common.helpers.PageResponse;
import com.faxriddin.cargo.security.AdminOnly;
import com.faxriddin.cargo.security.StaffOnly;
import com.faxriddin.cargo.warehouse.dto.WarehouseRequest;
import com.faxriddin.cargo.warehouse.dto.WarehouseResponse;
import com.faxriddin.cargo.warehouse.service.WarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/warehouses")
@StaffOnly
@Tag(name = "Warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    @Operation(summary = "List warehouses")
    @GetMapping
    public PageResponse<WarehouseResponse> list(@RequestParam(required = false) Boolean active, @Parameter(hidden = true) @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return warehouseService.list(active, pageable);
    }

    @Operation(summary = "Get warehouse by ID")
    @GetMapping("/{id}")
    public WarehouseResponse getWarehouseById(@PathVariable Long id) {
        return warehouseService.get(id);
    }

    @AdminOnly
    @Operation(summary = "Add a Warehouse")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WarehouseResponse create(@Valid @RequestBody WarehouseRequest request) {
        return warehouseService.create(request);
    }

    @AdminOnly
    @Operation(summary = "Update warehouse details")
    @PutMapping("/{id}")
    public WarehouseResponse updateWarehouse(@PathVariable Long id, @Valid @RequestBody WarehouseRequest request) {
        return warehouseService.update(id, request);
    }

    @AdminOnly
    @Operation(summary = "Activate Warehouse")
    @PostMapping("/{id}/activate")
    public WarehouseResponse activateWarehouse(@PathVariable Long id) {
        return warehouseService.active(id);
    }

    @AdminOnly
    @Operation(summary = "Deactivate Warehouse")
    @PostMapping("/{id}/deactivate")
    public WarehouseResponse deActivateWarehouse(@PathVariable Long id) {
        return warehouseService.deactive(id);
    }
}
