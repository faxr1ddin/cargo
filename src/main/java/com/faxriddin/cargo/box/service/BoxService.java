package com.faxriddin.cargo.box.service;

import com.faxriddin.cargo.box.dto.response.BoxResponse;
import com.faxriddin.cargo.box.dto.request.ChangeBoxStatusRequest;
import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.box.mapper.BoxMapper;
import com.faxriddin.cargo.box.repository.BoxRepository;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.tracking.TrackingNumbers;
import com.faxriddin.cargo.warehouse.entity.Warehouse;
import com.faxriddin.cargo.warehouse.service.WarehouseAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class BoxService {

    private final BoxRepository boxRepository;
    private final WarehouseAccessService warehouseAccessService;
    private final BoxStatusService boxStatusService;
    private final BoxMapper boxMapper;

    @Transactional(readOnly = true)
    public BoxResponse getByTrackingNumber(String trackingNumber) {
        String normalized = normalizeTrackingNumber(trackingNumber);
        Box box = boxRepository.findByTrackingNumber(normalized).orElseThrow(() -> new NotFoundException("Box", normalized));
        return boxMapper.toResponse(box);
    }

    @Transactional
    public BoxResponse changeStatus(String trackingNumber, ChangeBoxStatusRequest request, AppUserDetails principal) {
        String normalized = normalizeTrackingNumber(trackingNumber);
        Box box = boxRepository.findByTrackingNumber(normalized).orElseThrow(() -> new NotFoundException("Box", normalized));

        Warehouse currentWarehouse = box.getCurrentWarehouse();
        if (currentWarehouse != null) {
            warehouseAccessService.requireAccess(principal, currentWarehouse.getId());
        }

        BoxStatus previousStatus = box.getStatus();
        String comment = request.comment() != null ? request.comment().trim() : null;
        boxStatusService.change(box, request.status(), principal.getId(), comment);

        log.info("Box {} status changed {} -> {} by user {}", normalized, previousStatus, request.status(), principal.getId());
        return boxMapper.toResponse(box);
    }

    @Transactional
    public BoxResponse delete(String trackingNumber, String reason, AppUserDetails appUserDetails) {
        String normalized = normalizeTrackingNumber(trackingNumber);
        Box box = boxRepository.findByTrackingNumber(normalized).orElseThrow(() -> new NotFoundException("Box", normalized));

        box.getStatus().requireMoveTo(BoxStatus.DELETED, normalized);
        warehouseAccessService.requireAccess(appUserDetails, box.getCurrentWarehouse().getId());

        boxStatusService.change(box, BoxStatus.DELETED, appUserDetails.getId(), "Deleted: " + reason.trim());
        box.setCurrentWarehouse(null);
        return boxMapper.toResponse(box);
    }

    private String normalizeTrackingNumber(String trackingNumber) {
        return trackingNumber == null ? "" : trackingNumber.trim().toUpperCase(Locale.ROOT);
    }
}