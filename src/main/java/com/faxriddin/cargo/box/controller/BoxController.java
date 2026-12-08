package com.faxriddin.cargo.box.controller;

import com.faxriddin.cargo.box.dto.request.DeleteBoxRequest;
import com.faxriddin.cargo.box.dto.request.MeasureBoxRequest;
import com.faxriddin.cargo.box.dto.response.HistoryEntryResponse;
import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.service.HistoryService;
import com.faxriddin.cargo.box.service.MeasuringService;
import com.faxriddin.cargo.security.annotations.ManagerOrAdmin;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.box.dto.response.BoxResponse;
import com.faxriddin.cargo.box.dto.request.ChangeBoxStatusRequest;
import com.faxriddin.cargo.box.service.BoxService;
import com.faxriddin.cargo.tracking.validation.ValidTrackingNumber;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boxes")
@RequiredArgsConstructor
@Tag(name = "Boxes")
public class BoxController {

    private final BoxService boxService;
    private final MeasuringService measuringService;
    private final HistoryService historyService;

    @Operation(summary = "Get box by tracking number", description = "Returns box details and current status by tracking number.")
    @GetMapping("/{trackingNumber}")
    public BoxResponse getByTrackingNumber(@PathVariable String trackingNumber) {
        return boxService.getByTrackingNumber(trackingNumber);
    }

    @Operation(summary = "Change box status", description = "A manager of the box's current warehouse (or SUPER_ADMIN) transitions the box status.")
    @ManagerOrAdmin
    @PatchMapping("/{trackingNumber}/status")
    public BoxResponse changeStatus(@PathVariable String trackingNumber, @Valid @RequestBody ChangeBoxStatusRequest request, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return boxService.changeStatus(trackingNumber, request, appUserDetails);
    }

    @Operation(summary = "Measure a box", description = "Weight in kg, sides in cm. The price is calculated from the route's active tariff and frozen " + "on the box. A box can be re-measured while it is in the warehouse and not loaded.")
    @ManagerOrAdmin
    @PostMapping("/{trackingNumber}/measure")
    public BoxResponse measure(@PathVariable @ValidTrackingNumber String trackingNumber, @Valid @RequestBody MeasureBoxRequest request, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return measuringService.measure(trackingNumber, request, appUserDetails);
    }

    @Operation(summary = "Delete a box", description = "Only before loading. The reason is required")
    @ManagerOrAdmin
    @PostMapping("/{trackingNumber}/delete")
    public BoxResponse delete(@PathVariable @ValidTrackingNumber String trackingNumber, @Valid @RequestBody DeleteBoxRequest request, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return boxService.delete(trackingNumber, request.reason(), appUserDetails);
    }

    @Operation(summary = "History of box")
    @GetMapping("/{trackingNumber}/history")
    public List<HistoryEntryResponse> history(@PathVariable @ValidTrackingNumber String trackingNumber, @Parameter(hidden = true) @AuthenticationPrincipal AppUserDetails appUserDetails) {
        return historyService.boxHistory(trackingNumber, appUserDetails);
    }
}