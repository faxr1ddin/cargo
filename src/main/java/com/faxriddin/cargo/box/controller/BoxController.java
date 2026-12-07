package com.faxriddin.cargo.box.controller;

import com.faxriddin.cargo.security.annotations.ManagerOrAdmin;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.box.dto.BoxResponse;
import com.faxriddin.cargo.box.dto.ChangeBoxStatusRequest;
import com.faxriddin.cargo.box.service.BoxService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/boxes")
@RequiredArgsConstructor
@Tag(name = "Boxes")
public class BoxController {

    private final BoxService boxService;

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
}