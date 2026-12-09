package com.faxriddin.cargo.truck.service;

import com.faxriddin.cargo.box.mapper.BoxMapper;
import com.faxriddin.cargo.box.repository.BoxRepository;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.route.entity.Route;
import com.faxriddin.cargo.route.mapper.RouteMapper;
import com.faxriddin.cargo.route.repository.RouteRepository;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.truck.dto.request.CreateTruckRequest;
import com.faxriddin.cargo.truck.dto.response.TruckResponse;
import com.faxriddin.cargo.truck.entity.Truck;
import com.faxriddin.cargo.truck.entity.TruckStatus;
import com.faxriddin.cargo.truck.repository.TruckRepository;
import com.faxriddin.cargo.user.repository.UserRepository;
import com.faxriddin.cargo.warehouse.service.WarehouseAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class TruckService {

    private final TruckRepository truckRepository;
    private final RouteRepository routeRepository;
    private final WarehouseAccessService warehouseAccessService;
    private final UserRepository userRepository;
    private final BoxRepository boxRepository;
    private final BoxMapper boxMapper;
    private final RouteMapper routeMapper;

    @Transactional
    public TruckResponse create(CreateTruckRequest request, AppUserDetails appUserDetails) {
        Route route = routeRepository.findById(request.routeId()).orElseThrow(() -> new NotFoundException("Route", request.routeId()));
        if (!route.isActive()) {
            throw new BusinessException("Route is inactive");
        }
        warehouseAccessService.requireAccess(appUserDetails, route.getFromWarehouse().getId());

        Truck truck = new Truck();
        truck.setRoute(route);
        truck.setPlateNumber(request.plateNumber().trim().toUpperCase(Locale.ROOT));
        truck.setDriverName(request.driverName().trim());
        truck.setCapacityKg(request.capacityKg());
        truck.setStatus(TruckStatus.LOADING);
        truck.setCreatedBy(userRepository.getReferenceById(appUserDetails.getId()));
        truckRepository.save(truck);
        log.info("Truck {} ({}) created by user {}", truck.getId(), truck.getPlateNumber(), appUserDetails.getId());
        return toResponse(truck);
    }

    @Transactional(readOnly = true)
    public TruckResponse getById(Long id) {
        return toResponse(truckRepository.findById(id).orElseThrow(() -> new NotFoundException("Truck", id)));
    }

    TruckResponse toResponse(Truck truck) {
        BigDecimal weight = boxRepository.billableWeightOnTruck(truck.getId());
        return new TruckResponse(truck.getId(), routeMapper.toShort(truck.getRoute()), truck.getPlateNumber(), truck.getDriverName(), truck.getCapacityKg(), truck.getStatus(), truck.getDepartedAt(), truck.getDelayReason(), weight == null ? BigDecimal.ZERO.setScale(2) : weight, boxRepository.findByTruckIdOrderById(truck.getId()).stream().map(boxMapper::toResponse).toList());
    }
}