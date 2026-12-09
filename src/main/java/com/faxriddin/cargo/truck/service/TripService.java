package com.faxriddin.cargo.truck.service;

import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.box.repository.BoxRepository;
import com.faxriddin.cargo.box.service.BoxStatusService;
import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.truck.dto.request.RoadStatusRequest;
import com.faxriddin.cargo.truck.dto.response.TruckResponse;
import com.faxriddin.cargo.truck.entity.Truck;
import com.faxriddin.cargo.truck.entity.TruckStatus;
import com.faxriddin.cargo.truck.events.TruckArrivedEvent;
import com.faxriddin.cargo.truck.events.TruckDelayedEvent;
import com.faxriddin.cargo.truck.events.TruckDepartedEvent;
import com.faxriddin.cargo.truck.repository.TruckRepository;
import com.faxriddin.cargo.warehouse.entity.Warehouse;
import com.faxriddin.cargo.warehouse.service.WarehouseAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripService {

    private static final Set<TruckStatus> ROAD_STATUSES = EnumSet.of(TruckStatus.CUSTOMS, TruckStatus.DELAYED, TruckStatus.IN_TRANSIT);

    private final TruckRepository truckRepository;
    private final BoxRepository boxRepository;
    private final WarehouseAccessService warehouseAccess;
    private final BoxStatusService boxStatusService;
    private final TruckService truckService;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional
    public TruckResponse depart(Long truckId, AppUserDetails appUserDetails) {
        Truck truck = lock(truckId);
        warehouseAccess.requireAccess(appUserDetails, truck.getRoute().getFromWarehouse().getId());

        if (truck.getStatus() != TruckStatus.LOADING) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION, "Truck: " + truck.getPlateNumber() + " has already departed");
        }

        List<Box> boxes = boxRepository.findByTruckIdOrderById(truckId);
        if (boxes.isEmpty()) {
            throw new BusinessException("Truck: " + truck.getPlateNumber() + " is empty and cannot depart");
        }

        truck.setStatus(TruckStatus.LOADED);
        truck.setDepartedAt(Instant.now(clock));
        for (Box box : boxes) {
            boxStatusService.change(box, BoxStatus.LOADED, appUserDetails.getId(), "Truck: " + truck.getPlateNumber() + " departed");
            box.setCurrentWarehouse(null);
        }
        eventPublisher.publishEvent(new TruckDepartedEvent(truckId, shipmentIdsOf(boxes)));
        log.info("Truck {} departed with {} boxes (user {})", truckId, boxes.size(), appUserDetails.getId());
        return truckService.toResponse(truck);
    }

    @Transactional
    public TruckResponse changeRoadStatus(Long truckId, RoadStatusRequest request, AppUserDetails appUserDetails) {
        TruckStatus status = request.status();
        if (!ROAD_STATUSES.contains(status)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "The road status must be CUSTOMS, DELAYED, IN_TRANSIT");
        }
        String reason = (request.reason() == null || request.reason().isBlank()) ? null : request.reason().trim();
        if (status == TruckStatus.DELAYED && reason == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "The reason is required when truck is delayed");
        }

        Truck truck = lock(truckId);
        truck.getStatus().requireMoveTo(status, truck.getPlateNumber());

        List<Box> boxes = boxRepository.findByTruckIdOrderById(truckId);
        truck.setStatus(status);
        truck.setDelayReason(status == TruckStatus.DELAYED ? reason : null);

        String comment = "Truck " + truck.getPlateNumber() + " is " + status + ((reason != null) ? ":" + reason : "");
        boxes.forEach(box -> boxStatusService.change(box, status.boxStatus(), appUserDetails.getId(), comment));

        if (status == TruckStatus.DELAYED) {
            eventPublisher.publishEvent(new TruckDelayedEvent(truckId, reason, shipmentIdsOf(boxes)));
        }
        log.info("Truck {} is now {} (user {})", truckId, status, appUserDetails.getId());
        return truckService.toResponse(truck);
    }

    @Transactional
    public TruckResponse arrive(Long truckId, AppUserDetails appUserDetails) {
        Truck truck = lock(truckId);
        Warehouse destination = truck.getRoute().getToWarehouse();
        warehouseAccess.requireAccess(appUserDetails, destination.getId());
        truck.getStatus().requireMoveTo(TruckStatus.ARRIVED, truck.getPlateNumber());

        List<Box> boxes = boxRepository.findByTruckIdOrderById(truckId);
        truck.setStatus(TruckStatus.ARRIVED);
        truck.setDelayReason(null);

        for (Box box : boxes) {
            boxStatusService.change(box, BoxStatus.ARRIVED, appUserDetails.getId(), "Truck: " + truck.getPlateNumber() + " arrived at " + destination.getName());
            box.setCurrentWarehouse(destination);
        }
        eventPublisher.publishEvent(new TruckArrivedEvent(truckId, shipmentIdsOf(boxes)));
        log.info("Truck {} arrived at warehouse {} (user {})", truckId, destination.getId(), appUserDetails.getId());
        return truckService.toResponse(truck);
    }

    private Truck lock(Long truckId) {
        return truckRepository.findByIdForUpdate(truckId).orElseThrow(() -> new NotFoundException("Truck", truckId));
    }

    private Set<Long> shipmentIdsOf(List<Box> boxes) {
        return boxes.stream().map(box -> box.getShipment().getId()).collect(Collectors.toCollection(TreeSet::new));
    }
}


