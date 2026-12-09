package com.faxriddin.cargo.shipment.controller;

import com.faxriddin.cargo.box.dto.response.HistoryEntryResponse;
import com.faxriddin.cargo.box.service.HistoryService;
import com.faxriddin.cargo.finance.service.HandOverService;
import com.faxriddin.cargo.security.annotations.ManagerOrAdmin;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.shipment.dto.ReceiveShipmentRequest;
import com.faxriddin.cargo.shipment.dto.ShipmentResponse;
import com.faxriddin.cargo.shipment.service.ShipmentService;
import com.faxriddin.cargo.tracking.validation.ValidTrackingNumber;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
@Tag(name = "Shipments")
public class ShipmentController {

    private final ShipmentService shipmentService;
    private final HistoryService historyService;
    private final HandOverService handOverService;

    @Operation(summary = "Receive a shipment", description = "A manager of the route's origin warehouse (or SUPER_ADMIN) receives 1-100 boxes " + "for a client. Every box gets a tracking number and the status RECEIVED.")
    @ManagerOrAdmin
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShipmentResponse receive(@Valid @RequestBody ReceiveShipmentRequest request, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails principal) {
        return shipmentService.receive(request, principal);
    }

    @Operation(summary = "Shipment details with its boxes", description = "Staff see any shipment; a client sees only their own")
    @GetMapping("/{id}")
    public ShipmentResponse get(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails principal) {
        return shipmentService.getById(id, principal);
    }

    @Operation(summary = "History of shipment", description = "All status changes of all its boxes")
    @GetMapping("/{id}/history")
    public List<HistoryEntryResponse> history(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return historyService.shipmentHistory(id, appUserDetails);
    }

    @Operation(summary = "Hand over a shipment to the client", description = "A manager of the destination warehouse hands over all ARRIVED boxes of the shipment. " + "The amount is charged from the client's balance in the same transaction.")
    @ManagerOrAdmin
    @PostMapping("/{id}/hand-over")
    public ShipmentResponse handOver(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails principal) {
        return handOverService.handOver(id, principal);
    }
}