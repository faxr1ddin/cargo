package com.faxriddin.cargo.route.service;

import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.common.helpers.PageResponse;
import com.faxriddin.cargo.common.helpers.SortWhitelist;
import com.faxriddin.cargo.route.dto.request.RouteRequest;
import com.faxriddin.cargo.route.dto.response.RouteResponse;
import com.faxriddin.cargo.route.entity.Route;
import com.faxriddin.cargo.route.mapper.RouteMapper;
import com.faxriddin.cargo.route.repository.RouteRepository;
import com.faxriddin.cargo.tariff.dto.TariffResponse;
import com.faxriddin.cargo.tariff.entity.Tariff;
import com.faxriddin.cargo.tariff.mapper.TariffMapper;
import com.faxriddin.cargo.tariff.repository.TariffRepository;
import com.faxriddin.cargo.warehouse.entity.Warehouse;
import com.faxriddin.cargo.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RouteService {

    private final RouteRepository routeRepository;
    private final WarehouseRepository warehouseRepository;
    private final TariffRepository tariffRepository;
    private final RouteMapper routeMapper;
    private final TariffMapper tariffMapper;

    @Transactional
    public RouteResponse create(RouteRequest request) {

        if (request.fromWarehouseId().equals(request.toWarehouseId())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "A route needs two different warehouses");
        }

        Warehouse fromWarehouse = warehouseRepository.findById(request.fromWarehouseId()).orElseThrow(() -> new NotFoundException("Warehouse", request.fromWarehouseId()));

        Warehouse toWarehouse = warehouseRepository.findById(request.toWarehouseId()).orElseThrow(() -> new NotFoundException("Warehouse", request.toWarehouseId()));

        if (!fromWarehouse.isActive()) {
            throw new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "Source warehouse is inactive");
        }

        if (!toWarehouse.isActive()) {
            throw new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "Destination warehouse is inactive");
        }

        boolean routeExists = routeRepository.findByFromWarehouseIdAndToWarehouseId(fromWarehouse.getId(), toWarehouse.getId()).isPresent();

        if (routeExists) {
            throw new BusinessException(ErrorCode.CONFLICT, "Route already exists between these warehouses");
        }

        Route route = new Route();
        route.setFromWarehouse(fromWarehouse);
        route.setToWarehouse(toWarehouse);
        route.setCurrency(request.currency());

        Route saved = routeRepository.save(route);

        log.info("Route created: id={}, fromWarehouseId={}, toWarehouseId={}, currency={}", saved.getId(), fromWarehouse.getId(), toWarehouse.getId(), saved.getCurrency());

        return routeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<RouteResponse> list(Boolean active, Pageable pageable) {

        SortWhitelist.check(pageable, Set.of("id", "currency", "active", "createdAt"));

        Page<Route> page = (active == null) ? routeRepository.findAll(pageable) : routeRepository.findByActive(active, pageable);

        List<Long> routeIds = page.getContent().stream().map(Route::getId).toList();

        Map<Long, Tariff> tariffsByRouteId = routeIds.isEmpty() ? Map.of() : tariffRepository.findByActiveTrueAndRouteIdIn(routeIds).stream().collect(Collectors.toMap(tariff -> tariff.getRoute().getId(), Function.identity()));

        Page<RouteResponse> responsePage = page.map(route -> {
            RouteResponse response = routeMapper.toResponse(route);

            Tariff tariff = tariffsByRouteId.get(route.getId());

            TariffResponse tariffResponse = (tariff == null) ? null : tariffMapper.toResponse(tariff);

            return response.withActiveTariff(tariffResponse);
        });

        return PageResponse.from(responsePage);
    }

    @Transactional(readOnly = true)
    public RouteResponse get(Long id) {
        Route route = routeRepository.findById(id).orElseThrow(() -> new NotFoundException("Route", id));

        TariffResponse activeTariff = tariffRepository.findByRouteIdAndActiveTrue(id).map(tariffMapper::toResponse).orElse(null);

        return routeMapper.toResponse(route).withActiveTariff(activeTariff);
    }

    @Transactional
    public RouteResponse active(Long id) {
        Route route = routeRepository.findById(id).orElseThrow(() -> new NotFoundException("Route", id));

        if (!route.getFromWarehouse().isActive()) {
            throw new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "Source warehouse is inactive");
        }

        if (!route.getToWarehouse().isActive()) {
            throw new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "Destination warehouse is inactive");
        }
        route.setActive(true);
        log.info("Route activated: id={}", route.getId());
        return getRouteDetail(route);
    }

    @Transactional
    public RouteResponse deactivate(Long id) {
        Route route = routeRepository.findById(id).orElseThrow(() -> new NotFoundException("Route", id));

        route.setActive(false);

        log.info("Route deactivated: id={}", route.getId());

        return getRouteDetail(route);
    }

    private RouteResponse getRouteDetail(Route route) {
        TariffResponse activeTariff = tariffRepository.findByRouteIdAndActiveTrue(route.getId()).map(tariffMapper::toResponse).orElse(null);

        return routeMapper.toResponse(route).withActiveTariff(activeTariff);
    }
}