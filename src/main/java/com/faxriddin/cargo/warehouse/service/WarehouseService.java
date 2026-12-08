package com.faxriddin.cargo.warehouse.service;

import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.common.helpers.PageResponse;
import com.faxriddin.cargo.common.helpers.SortWhitelist;
import com.faxriddin.cargo.country.entity.Country;
import com.faxriddin.cargo.country.repository.CountryRepository;
import com.faxriddin.cargo.route.repository.RouteRepository;
import com.faxriddin.cargo.warehouse.dto.request.WarehouseRequest;
import com.faxriddin.cargo.warehouse.dto.response.WarehouseResponse;
import com.faxriddin.cargo.warehouse.entity.Warehouse;
import com.faxriddin.cargo.warehouse.mapper.WarehouseMapper;
import com.faxriddin.cargo.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class WarehouseService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "name", "address", "active", "createdAt");
    private final WarehouseRepository warehouseRepository;
    private final CountryRepository countryRepository;
    private final WarehouseMapper warehouseMapper;
    private final RouteRepository routeRepository;

    @Transactional
    public WarehouseResponse create(WarehouseRequest request) {
        String name = request.name().trim();
        if (name.isBlank() || warehouseRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException(ErrorCode.CONFLICT, "Warehouse name is empty or already exists");
        }

        Long countryId = request.countryId();
        Country country = countryRepository.findById(countryId).orElseThrow(() -> new NotFoundException("Country", countryId));

        Warehouse warehouse = new Warehouse();
        warehouse.setName(name);
        warehouse.setCountry(country);
        warehouse.setAddress(request.address().trim());
        warehouse.setActive(true);

        Warehouse saved = warehouseRepository.save(warehouse);
        log.info("Warehouse created: id={}, name={}, countryId={}", saved.getId(), saved.getName(), country.getId());
        return warehouseMapper.toResponse(saved);
    }

    @Transactional
    public WarehouseResponse update(Long id, WarehouseRequest warehouseRequest) {
        Warehouse warehouse = warehouseRepository.findById(id).orElseThrow(() -> new NotFoundException("Warehouse", id));

        String name = warehouseRequest.name().trim();

        if (name.isBlank() || warehouseRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BusinessException(ErrorCode.CONFLICT, "Warehouse name is empty or already have this name already exists in another warehouse");
        }

        Long countryId = warehouseRequest.countryId();

        Country country = countryRepository.findById(countryId).orElseThrow(() -> new NotFoundException("Country", countryId));

        warehouse.setName(name);
        warehouse.setCountry(country);
        warehouse.setAddress(warehouseRequest.address());

        Warehouse updated = warehouseRepository.save(warehouse);

        log.info("Warehouse updated: id={}, name={}, countryId={}", updated.getId(), updated.getName(), country.getId());

        return warehouseMapper.toResponse(updated);
    }

    @Transactional(readOnly = true)
    public PageResponse<WarehouseResponse> list(Boolean active, Pageable pageable) {
        SortWhitelist.check(pageable, SORTABLE_FIELDS);

        Page<Warehouse> page = (active == null) ? warehouseRepository.findAll(pageable) : warehouseRepository.findByActive(active, pageable);

        return PageResponse.from(page.map(warehouseMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public WarehouseResponse get(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id).orElseThrow(() -> new NotFoundException("Warehouse ", id));

        return warehouseMapper.toResponse(warehouse);
    }

    @Transactional
    public WarehouseResponse active(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id).orElseThrow(() -> new NotFoundException("Warehouse ", id));

        warehouse.setActive(true);
        log.info("Warehouse activated: id={}, name={}", warehouse.getId(), warehouse.getName());

        return warehouseMapper.toResponse(warehouse);
    }

    @Transactional
    public WarehouseResponse deactive(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id).orElseThrow(() -> new NotFoundException("Warehouse ", id));

        if (warehouse.isActive() && routeRepository.existsActiveRouteByWarehouse(id)) {
            throw new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "Aktiv routelari bor omborni o'chirib bo'lmaydi");
        }
        warehouse.setActive(false);
        log.info("Warehouse deactivated: id={}, name={}", warehouse.getId(), warehouse.getName());

        return warehouseMapper.toResponse(warehouse);
    }
}