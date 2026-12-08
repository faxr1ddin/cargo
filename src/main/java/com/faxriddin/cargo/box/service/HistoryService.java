package com.faxriddin.cargo.box.service;

import com.faxriddin.cargo.box.dto.response.HistoryEntryResponse;
import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.mapper.HistoryMapper;
import com.faxriddin.cargo.box.repository.BoxRepository;
import com.faxriddin.cargo.box.repository.BoxStatusHistoryRepository;
import com.faxriddin.cargo.common.exceptions.NotFoundException;
import com.faxriddin.cargo.security.ClientDataScope;
import com.faxriddin.cargo.security.user.AppUserDetails;
import com.faxriddin.cargo.shipment.entity.Shipment;
import com.faxriddin.cargo.shipment.repository.ShipmentRepository;
import com.faxriddin.cargo.tracking.TrackingNumbers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final BoxRepository boxRepository;
    private final BoxStatusHistoryRepository boxStatusHistoryRepository;
    private final HistoryMapper historyMapper;
    private final ShipmentRepository shipmentRepository;

    @Transactional
    public List<HistoryEntryResponse> boxHistory(String trackingNumber, AppUserDetails appUserDetails) {
        String number = TrackingNumbers.requireValid(trackingNumber);
        Box box = boxRepository.findByTrackingNumber(number).orElseThrow(() -> new NotFoundException("Box", number));
        ClientDataScope.requireOwnData(appUserDetails, box.getShipment().getClient().getUser().getId(), "Box", number);
        return boxStatusHistoryRepository.findByBoxIdOrderById(box.getId()).stream().map(historyMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<HistoryEntryResponse> shipmentHistory(Long shipmentId, AppUserDetails appUserDetails) {
        Shipment shipment = shipmentRepository.findById(shipmentId).orElseThrow(() -> new NotFoundException("Shipment", shipmentId));
        ClientDataScope.requireOwnData(appUserDetails, shipment.getClient().getUser().getId(), "shipment", shipmentId);

        return boxStatusHistoryRepository.findByBox_Shipment_IdOrderById(shipmentId).stream().map(historyMapper::toResponse).toList();
    }
}
