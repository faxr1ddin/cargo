package com.faxriddin.cargo.box.service;

import com.faxriddin.cargo.box.dto.request.MeasureBoxRequest;
import com.faxriddin.cargo.box.dto.response.BoxResponse;
import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.box.entity.Measurement;
import com.faxriddin.cargo.box.mapper.BoxMapper;
import com.faxriddin.cargo.box.repository.BoxRepository;
import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.common.helpers.CurrencyCode;
import com.faxriddin.cargo.pricing.calculator.PriceCalculator;
import com.faxriddin.cargo.pricing.dto.BoxMeasurements;
import com.faxriddin.cargo.pricing.dto.PriceResult;
import com.faxriddin.cargo.pricing.dto.TariffRates;
import com.faxriddin.cargo.route.entity.Route;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.shipment.event.ShipmentFullyMeasuredEvent;
import com.faxriddin.cargo.shipment.repository.ShipmentRepository;
import com.faxriddin.cargo.tariff.entity.Tariff;
import com.faxriddin.cargo.tariff.repository.TariffRepository;
import com.faxriddin.cargo.tracking.TrackingNumbers;
import com.faxriddin.cargo.user.repository.UserRepository;
import com.faxriddin.cargo.warehouse.service.WarehouseAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class MeasuringService {

    private static final Set<BoxStatus> MEASURABLE = EnumSet.of(BoxStatus.RECEIVED, BoxStatus.MEASURED);

    private final BoxRepository boxRepository;
    private final ShipmentRepository shipmentRepository;
    private final TariffRepository tariffRepository;
    private final UserRepository userRepository;
    private final WarehouseAccessService warehouseAccessService;
    private final PriceCalculator priceCalculator;
    private final BoxStatusService boxStatusService;
    private final ApplicationEventPublisher eventPublisher;
    private final BoxMapper boxMapper;
    private final Clock clock;

    @Transactional
    public BoxResponse measure(String rawNumber, MeasureBoxRequest request, AppUserDetails appUserDetails) {
        String number = TrackingNumbers.requireValid(rawNumber);
        Box box = boxRepository.findByTrackingNumber(number).orElseThrow(() -> new NotFoundException("Box", number));
        if (!MEASURABLE.contains(box.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION, "Box " + number + " cannot be measured in status " + box.getStatus() + ": only boxes that are in the warehouse and not loaded can be measured");
        }
        warehouseAccessService.requireAccess(appUserDetails, box.getCurrentWarehouse().getId());

        Long shipmentId = box.getShipment().getId();
        shipmentRepository.findByIdForUpdate(shipmentId).orElseThrow(() -> new NotFoundException("Shipment", shipmentId));

        Route route = box.getShipment().getRoute();
        Tariff tariff = tariffRepository.findByRouteIdAndActiveTrue(route.getId()).orElseThrow(() -> new BusinessException("The route has no active tariff. Ask the admin to create one"));

        BoxMeasurements input = new BoxMeasurements(request.weightKg(), request.lengthCm(), request.widthCm(), request.heightCm());
        PriceResult priceResult = priceCalculator.calculate(input, new TariffRates(tariff.getPricePerKg(), tariff.getMinBillableWeight(), tariff.getVolumetricDivisor()));
        boolean firstMeasurement = box.getStatus() == BoxStatus.RECEIVED;
        Measurement previous = box.getMeasurement();

        box.setMeasurement(Measurement.of(input, priceResult, route.getCurrency(), tariff, userRepository.getReferenceById(appUserDetails.getId()), Instant.now(clock)));
        String description = describe(input, priceResult, route.getCurrency());
        if (firstMeasurement) {
            boxStatusService.change(box, BoxStatus.MEASURED, appUserDetails.getId(), "MeasuredL " + description);
        } else {
            boxStatusService.recordEvent(box, appUserDetails.getId(), "Re-measured: " + description + " (previous amount " + previous.getAmount().toPlainString() + ")");
        }
        if (firstMeasurement && boxRepository.countByShipmentIdAndStatus(shipmentId, BoxStatus.RECEIVED) == 0) {
            eventPublisher.publishEvent(new ShipmentFullyMeasuredEvent(shipmentId));
            log.info("Shipment {} is fully measured", shipmentId);
        }
        log.info("Box {} measured by user {}: billable {} kg, amount {} {}", number, appUserDetails.getId(), priceResult.billableWeightKg(), priceResult.amount(), route.getCurrency());
        return boxMapper.toResponse(box);
    }

    private String describe(BoxMeasurements measurements, PriceResult priceResult, CurrencyCode currencyCode) {
        return "%s kg, %sx%sx%s cm, billable %s kg, %s %s".formatted(measurements.weightKg().toPlainString(), measurements.lengthCm().toPlainString(), measurements.widthCm().toPlainString(), measurements.heightCm().toPlainString(), priceResult.billableWeightKg().toPlainString(), priceResult.amount().toPlainString(), currencyCode);
    }
}
