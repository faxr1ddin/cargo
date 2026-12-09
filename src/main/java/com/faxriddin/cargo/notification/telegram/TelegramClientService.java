package com.faxriddin.cargo.notification.telegram;

import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.box.repository.BoxRepository;
import com.faxriddin.cargo.client.entity.Client;
import com.faxriddin.cargo.client.repository.ClientRepository;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.common.helpers.PhoneNumbers;
import com.faxriddin.cargo.shipment.entity.ShipmentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TelegramClientService {

    private final ClientRepository clientRepository;
    private final BoxRepository boxRepository;

    @Transactional
    public String link(long chatId, String clientCode, String phone) {
        String normalizedPhone;
        try {
            normalizedPhone = PhoneNumbers.normalize(phone);
        } catch (BusinessException e) {
            return "The phone number is not valid. Example: C-1001 +998901234567";
        }

        Optional<Client> match = clientRepository.findByClientCode(clientCode.toUpperCase(Locale.ROOT)).filter(client -> client.getPhone().equals(normalizedPhone));
        if (match.isEmpty()) {
            return "The client code and the phone number do not match. Please check and try again.";
        }
        Client client = match.get();

        Optional<Client> linkedBefore = clientRepository.findByTelegramChatId(chatId);
        if (linkedBefore.isPresent() && !linkedBefore.get().getId().equals(client.getId())) {
            return "This chat is already linked to another client.";
        }

        client.setTelegramChatId(chatId);
        return "Done, " + client.getUser().getFullName() + "! You will get messages about your shipments here. " + "Send /my to see your shipments.";
    }

    @Transactional(readOnly = true)
    public String myShipments(long chatId) {
        Optional<Client> client = clientRepository.findByTelegramChatId(chatId);
        if (client.isEmpty()) {
            return "This chat is not linked yet. Send /start first.";
        }

        List<Box> boxes = boxRepository.findByShipment_Client_IdAndStatusNot(client.get().getId(), BoxStatus.DELETED);
        Map<Long, List<Box>> byShipment = boxes.stream().collect(Collectors.groupingBy(box -> box.getShipment().getId(), TreeMap::new, Collectors.toList()));

        List<String> lines = new ArrayList<>();
        byShipment.forEach((shipmentId, shipmentBoxes) -> {
            ShipmentStatus status = ShipmentStatus.of(shipmentBoxes.stream().map(Box::getStatus).toList());
            if (status != ShipmentStatus.DELIVERED_TO_CLIENT) {
                lines.add("Shipment #" + shipmentId + " - " + shipmentBoxes.get(0).getShipment().getCategory() + " - " + shipmentBoxes.size() + " boxes - " + status);
            }
        });
        return lines.isEmpty() ? "You have no active shipments." : String.join("\n", lines);
    }
}
