package com.faxriddin.cargo.shipment.service;

import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.box.repository.BoxRepository;
import com.faxriddin.cargo.box.service.BoxStatusService;
import com.faxriddin.cargo.client.entity.Client;
import com.faxriddin.cargo.client.repository.ClientRepository;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.route.entity.Route;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.shipment.dto.ReceiveShipmentRequest;
import com.faxriddin.cargo.shipment.dto.ShipmentResponse;
import com.faxriddin.cargo.shipment.entity.Shipment;
import com.faxriddin.cargo.shipment.mapper.ShipmentMapper;
import com.faxriddin.cargo.shipment.repository.ShipmentRepository;
import com.faxriddin.cargo.tracking.generator.TrackingNumberGenerator;
import com.faxriddin.cargo.user.repository.UserRepository;
import com.faxriddin.cargo.warehouse.entity.Warehouse;
import com.faxriddin.cargo.warehouse.service.WarehouseAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ClientRepository clientRepository;
    private final WarehouseAccessService warehouseAccessService;
    private final TrackingNumberGenerator trackingNumberGenerator;
    private final UserRepository userRepository;
    private final BoxRepository boxRepository;
    private final BoxStatusService boxStatusService;
    private final ShipmentMapper shipmentMapper;

    @Transactional
    public ShipmentResponse receive(ReceiveShipmentRequest request, AppUserDetails principal) {
        String clientCode = request.clientCode().trim().toUpperCase(Locale.ROOT);
        Client client = clientRepository.findByClientCode(clientCode).orElseThrow(() -> new NotFoundException("Client", request.clientCode()));

        Route route = client.getRoute();
        if (route == null || !route.isActive()) {
            throw new BusinessException("Route is inactive!");
        }

        Warehouse origin = route.getFromWarehouse();
        if (origin == null || !origin.isActive()) {
            String warehouseName = origin != null ? origin.getName() : "unknown";
            throw new BusinessException("Warehouse is inactive: " + warehouseName);
        }

        warehouseAccessService.requireAccess(principal, origin.getId());

        List<String> trackingNumbers = trackingNumberGenerator.generate(request.boxCount());

        Shipment shipment = new Shipment();
        shipment.setRoute(route);
        shipment.setClient(client);
        shipment.setCategory(request.category().trim());
        shipment.setComment(request.comment() != null ? request.comment().trim() : null);
        shipment.setBoxCount(request.boxCount());
        shipment.setReceivedBy(userRepository.getReferenceById(principal.getId()));
        shipmentRepository.save(shipment);

        List<Box> boxes = trackingNumbers.stream().map(number -> newBox(shipment, number, origin)).toList();
        boxRepository.saveAll(boxes);
        boxes.forEach(box -> boxStatusService.recordCreation(box, principal.getId()));

        log.info("Shipment {} received: client {}, {} boxes, by user {}", shipment.getId(), clientCode, boxes.size(), principal.getId());
        return shipmentMapper.toResponse(shipment, boxes);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getById(Long shipmentId, AppUserDetails principal) {
        Shipment shipment = shipmentRepository.findById(shipmentId).orElseThrow(() -> new NotFoundException("Shipment", shipmentId));

        boolean isClient = principal.getAuthorities().stream().anyMatch(a -> "ROLE_CLIENT".equals(a.getAuthority()));
        if (isClient) {
            Long ownerUserId = shipment.getClient() != null && shipment.getClient().getUser() != null ? shipment.getClient().getUser().getId() : null;
            if (ownerUserId == null || !ownerUserId.equals(principal.getId())) {
                throw new BusinessException("You do not have access to this shipment");
            }
        }

        List<Box> boxes = boxRepository.findByShipmentId(shipmentId);
        return shipmentMapper.toResponse(shipment, boxes);
    }

    private Box newBox(Shipment shipment, String trackingNumber, Warehouse origin) {
        Box box = new Box();
        box.setShipment(shipment);
        box.setTrackingNumber(trackingNumber);
        box.setCurrentWarehouse(origin);
        box.setStatus(BoxStatus.RECEIVED);
        return box;
    }
}