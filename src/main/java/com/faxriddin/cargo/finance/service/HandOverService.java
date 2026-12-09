package com.faxriddin.cargo.finance.service;

import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.box.repository.BoxRepository;
import com.faxriddin.cargo.box.service.BoxStatusService;
import com.faxriddin.cargo.client.entity.Client;
import com.faxriddin.cargo.client.repository.ClientRepository;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.finance.events.ShipmentDeliveredEvent;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.shipment.dto.ShipmentResponse;
import com.faxriddin.cargo.shipment.entity.Shipment;
import com.faxriddin.cargo.shipment.mapper.ShipmentMapper;
import com.faxriddin.cargo.shipment.repository.ShipmentRepository;
import com.faxriddin.cargo.warehouse.service.WarehouseAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HandOverService {

    private final ShipmentRepository shipmentRepository;
    private final ClientRepository clientRepository;
    private final BoxRepository boxRepository;
    private final WarehouseAccessService warehouseAccess;
    private final BalanceService balanceService;
    private final BoxStatusService boxStatusService;
    private final ApplicationEventPublisher eventPublisher;
    private final ShipmentMapper shipmentMapper;

    @Transactional
    public ShipmentResponse handOver(Long shipmentId, AppUserDetails actor) {
        Shipment shipment = shipmentRepository.findById(shipmentId).orElseThrow(() -> new NotFoundException("Shipment", shipmentId));

        warehouseAccess.requireAccess(actor, shipment.getRoute().getToWarehouse().getId());

        Long clientId = shipment.getClient().getId();
        Client client = clientRepository.findByIdForUpdate(clientId).orElseThrow(() -> new NotFoundException("Client", clientId));

        if (client.getUser().isBlocked()) {
            throw new BusinessException("The client is blocked: the cargo cannot be handed over");
        }

        List<Box> boxes = boxRepository.findByShipmentIdAndStatus(shipmentId, BoxStatus.ARRIVED);
        if (boxes.isEmpty()) {
            throw new BusinessException("Shipment " + shipmentId + " has no ARRIVED boxes to hand over");
        }

        BigDecimal amount = boxes.stream().map(box -> box.getMeasurement().getAmount()).reduce(BigDecimal.ZERO, BigDecimal::add);

        balanceService.charge(client, shipment, amount, "Hand-over of shipment " + shipmentId + " (" + boxes.size() + " boxes)", actor);

        for (Box box : boxes) {
            boxStatusService.change(box, BoxStatus.DELIVERED_TO_CLIENT, actor.getId(), "Handed over to the client");
            box.setCurrentWarehouse(null);
        }
        eventPublisher.publishEvent(new ShipmentDeliveredEvent(shipmentId));

        log.info("Shipment {} handed over: {} boxes, charged {} (user {})", shipmentId, boxes.size(), amount, actor.getId());
        return shipmentMapper.toResponse(shipment, boxRepository.findByShipmentIdAndStatusNotOrderById(shipmentId, BoxStatus.DELETED));
    }
}
