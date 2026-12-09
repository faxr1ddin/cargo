package com.faxriddin.cargo.truck.service;

import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.box.repository.BoxRepository;
import com.faxriddin.cargo.box.service.BoxStatusService;
import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.shipment.repository.ShipmentRepository;
import com.faxriddin.cargo.tracking.TrackingNumbers;
import com.faxriddin.cargo.truck.dto.response.TruckResponse;
import com.faxriddin.cargo.truck.entity.Truck;
import com.faxriddin.cargo.truck.entity.TruckStatus;
import com.faxriddin.cargo.truck.repository.TruckRepository;
import com.faxriddin.cargo.warehouse.service.WarehouseAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoadingService {

    private final TruckRepository truckRepository;
    private final BoxRepository boxRepository;
    private final ShipmentRepository shipmentRepository;
    private final WarehouseAccessService accessService;
    private final TruckService truckService;
    private final BoxStatusService boxStatusService;

    @Transactional
    public TruckResponse loadBox(Long truckId, String rawNumber, AppUserDetails appUserDetails) {
        String number = TrackingNumbers.requireValid(rawNumber);
        Truck truck = lockLoadingTruck(truckId, appUserDetails);
        Box box = boxRepository.findByTrackingNumber(number).orElseThrow(() -> new NotFoundException("Box", number));
        loadInto(truck, List.of(box), appUserDetails);
        return truckService.toResponse(truck);
    }

    @Transactional
    public TruckResponse loadShipment(Long truckId, Long shipmentId, AppUserDetails appUserDetails) {
        Truck truck = lockLoadingTruck(truckId, appUserDetails);

        shipmentRepository.findById(shipmentId).orElseThrow(() -> new NotFoundException("Shipment", shipmentId));
        List<Box> boxes = boxRepository.findByShipmentIdAndStatusNotOrderById(shipmentId, BoxStatus.DELETED);
        if (boxes.isEmpty()) {
            throw new BusinessException("Shipment: " + shipmentId + " has no boxes to load");
        }
        loadInto(truck, boxes, appUserDetails);
        return truckService.toResponse(truck);
    }

    @Transactional
    public TruckResponse removeBox(Long truckId, String rawNumber, AppUserDetails appUserDetails) {
        String number = TrackingNumbers.requireValid(rawNumber);
        Truck truck = lockLoadingTruck(truckId, appUserDetails);

        Box box = boxRepository.findByTrackingNumber(number).orElseThrow(() -> new NotFoundException("Box", number));
        if (box.getTruck() == null || !box.getTruck().getId().equals(truckId)) {
            throw new BusinessException("Box: " + number + " is not on this truck");
        }

        boxStatusService.change(box, BoxStatus.MEASURED, appUserDetails.getId(), "Taken off the truck: " + truck.getPlateNumber());
        box.setTruck(null);
        return truckService.toResponse(truck);
    }

    private void loadInto(Truck truck, List<Box> boxes, AppUserDetails appUserDetails) {
        Long routeId = truck.getRoute().getId();
        Long originId = truck.getRoute().getFromWarehouse().getId();

        List<String> problems = new ArrayList<>();
        for (Box box : boxes) {
            String number = box.getTrackingNumber();
            if (box.getStatus() != BoxStatus.MEASURED) {
                problems.add("box " + number + " is " + box.getStatus() + " (only MEASURED boxes can be loaded)");
            } else if (!box.getShipment().getRoute().getId().equals(routeId)) {
                problems.add("box " + number + " belongs to another route");
            } else if (box.getCurrentWarehouse() == null || !box.getCurrentWarehouse().getId().equals(originId)) {
                problems.add("box " + number + " is not in the warehouse of this truck");
            }
        }
        if (!problems.isEmpty()) {
            throw new BusinessException("Cannot load: " + String.join("; ", problems));
        }
        BigDecimal alreadyLoaded = boxRepository.billableWeightOnTruck(truck.getId());
        BigDecimal total = boxes.stream().map(box -> box.getMeasurement().getBillableWeightKg()).reduce(alreadyLoaded == null ? BigDecimal.ZERO : alreadyLoaded, BigDecimal::add);
        if (truck.getCapacityKg() != null && total.compareTo(truck.getCapacityKg()) > 0) {
            throw new BusinessException("Truck capacity exceeded: " + total.toPlainString() + " kg would be loaded, the capacity is " + truck.getCapacityKg().toPlainString() + " kg");
        }

        for (Box box : boxes) {
            box.setTruck(truck);
            boxStatusService.change(box, BoxStatus.LOADING, appUserDetails.getId(), "Loaded onto the truck " + truck.getPlateNumber());
        }
        log.info("{} box(es) loaded onto truck {} by user {}", boxes.size(), truck.getId(), appUserDetails.getId());
    }

    private Truck lockLoadingTruck(Long truckId, AppUserDetails appUserDetails) {
        Truck truck = truckRepository.findByIdForUpdate(truckId).orElseThrow(() -> new NotFoundException("Truck", truckId));
        accessService.requireAccess(appUserDetails, truck.getRoute().getFromWarehouse().getId());

        if (truck.getStatus() != TruckStatus.LOADING) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION, "Truck " + truck.getPlateNumber() + " is " + truck.getStatus() + ": boxes can only be added or removed while it is LOADING");
        }
        return truck;
    }

}