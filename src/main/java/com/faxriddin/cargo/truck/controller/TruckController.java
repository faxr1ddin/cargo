package com.faxriddin.cargo.truck.controller;

import com.faxriddin.cargo.security.annotations.ManagerOrAdmin;
import com.faxriddin.cargo.security.annotations.StaffOnly;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.tracking.validation.ValidTrackingNumber;
import com.faxriddin.cargo.truck.dto.request.CreateTruckRequest;
import com.faxriddin.cargo.truck.dto.request.LoadBoxRequest;
import com.faxriddin.cargo.truck.dto.request.RoadStatusRequest;
import com.faxriddin.cargo.truck.dto.response.TruckResponse;
import com.faxriddin.cargo.truck.service.LoadingService;
import com.faxriddin.cargo.truck.service.TripService;
import com.faxriddin.cargo.truck.service.TruckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trucks")
@Tag(name = "Trucks")
@StaffOnly
public class TruckController {

    private final TruckService truckService;
    private final LoadingService loadingService;
    private final TripService tripService;

    @ManagerOrAdmin
    @PostMapping
    @Operation(summary = "Add a truck")
    @ResponseStatus(HttpStatus.CREATED)
    public TruckResponse create(@Valid @RequestBody CreateTruckRequest request, @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return truckService.create(request, appUserDetails);
    }

    @Operation(summary = "Get Truck Info")
    @GetMapping("/{id}")
    public TruckResponse getById(@PathVariable Long id) {
        return truckService.getById(id);
    }

    @ManagerOrAdmin
    @PostMapping("/{id}/boxes")
    @Operation(summary = "Load one box by tracking number")
    public TruckResponse loadBox(@PathVariable Long id, @Valid @RequestBody LoadBoxRequest request, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return loadingService.loadBox(id, request.truckingNumber(), appUserDetails);
    }

    @ManagerOrAdmin
    @PostMapping("/{id}/shipments/{shipmentId}")
    @Operation(summary = "Load a whole shipment", description = "All its boxes or none")
    public TruckResponse loadShipment(@PathVariable Long id, @PathVariable Long shipmentId, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return loadingService.loadShipment(id, shipmentId, appUserDetails);
    }

    @ManagerOrAdmin
    @DeleteMapping("/{id}/boxes/{trackingNumber}")
    @Operation(summary = "Take a box off the truck")
    public TruckResponse removeBox(@PathVariable Long id, @PathVariable @ValidTrackingNumber String trackingNumber, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return loadingService.removeBox(id, trackingNumber, appUserDetails);
    }

    @ManagerOrAdmin
    @PostMapping("/{id}/depart")
    @Operation(summary = "Depart")
    public TruckResponse depart(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return tripService.depart(id, appUserDetails);
    }

    @ManagerOrAdmin
    @PostMapping("/{id}/road-status")
    @Operation(summary = "Set the road status")
    public TruckResponse changeRoadStatus(@PathVariable Long id, @Valid @RequestBody RoadStatusRequest request, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return tripService.changeRoadStatus(id, request, appUserDetails);
    }

    @ManagerOrAdmin
    @PostMapping("/{id}/arrive")
    @Operation(summary = "Confirm arrival")
    public TruckResponse arrive(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return tripService.arrive(id, appUserDetails);
    }
}