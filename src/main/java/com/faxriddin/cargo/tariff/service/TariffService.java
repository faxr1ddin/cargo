package com.faxriddin.cargo.tariff.service;

import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.route.entity.Route;
import com.faxriddin.cargo.route.repository.RouteRepository;
import com.faxriddin.cargo.tariff.dto.TariffRequest;
import com.faxriddin.cargo.tariff.dto.TariffResponse;
import com.faxriddin.cargo.tariff.entity.Tariff;
import com.faxriddin.cargo.tariff.mapper.TariffMapper;
import com.faxriddin.cargo.tariff.repository.TariffRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TariffService {

    private final TariffRepository tariffRepository;
    private final RouteRepository routeRepository;
    private final TariffMapper tariffMapper;

    @Transactional
    public TariffResponse create(Long routeId, TariffRequest request) {
        Route route = routeRepository.findById(routeId).orElseThrow(() -> new NotFoundException("Route", routeId));
        int replaced = tariffRepository.deactivateActiveByRoute(routeId);

        Tariff tariff = new Tariff();
        tariff.setRoute(route);
        tariff.setPricePerKg(request.pricePerKg());
        tariff.setMinBillableWeight(request.minBillableWeight());
        tariff.setVolumetricDivisor(request.volumetricDivisor());

        Tariff saved = tariffRepository.save(tariff);
        log.info("Tariff {} created for route {}, replaced {} active tariff(s)", saved.getId(), routeId, replaced);

        return tariffMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TariffResponse> history(Long routeId) {
        Route route = routeRepository.findById(routeId).orElseThrow(() -> new NotFoundException("Route", routeId));
        return tariffRepository.findByRouteIdOrderByIdDesc(routeId).stream().map(tariffMapper::toResponse).toList();
    }
}
