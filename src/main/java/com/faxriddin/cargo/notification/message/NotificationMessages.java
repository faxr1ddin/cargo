package com.faxriddin.cargo.notification.message;

import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.box.entity.Measurement;
import com.faxriddin.cargo.box.repository.BoxRepository;
import com.faxriddin.cargo.shipment.entity.Shipment;
import com.faxriddin.cargo.shipment.repository.ShipmentRepository;
import com.faxriddin.cargo.truck.entity.Truck;
import com.faxriddin.cargo.truck.events.TruckArrivedEvent;
import com.faxriddin.cargo.truck.events.TruckDelayedEvent;
import com.faxriddin.cargo.truck.events.TruckDepartedEvent;
import com.faxriddin.cargo.truck.repository.TruckRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class NotificationMessages {

    private final ShipmentRepository shipmentRepository;
    private final BoxRepository boxRepository;
    private final TruckRepository truckRepository;

    @Transactional(readOnly = true)
    public List<Notification> received(Long shipmentId) {
        return forShipment(shipmentId, shipment -> "Your cargo was received at " + shipment.getRoute().getFromWarehouse().getName() + ". Shipment #" + shipment.getId() + ", " + shipment.getBoxCount() + " boxes (" + shipment.getCategory() + ").");
    }

    @Transactional(readOnly = true)
    public List<Notification> measured(Long shipmentId) {
        return forShipment(shipmentId, shipment -> {
            BigDecimal total = boxRepository.findByShipmentIdAndStatusNotOrderById(shipmentId, BoxStatus.DELETED).stream().map(Box::getMeasurement).filter(Objects::nonNull).map(Measurement::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            return "Your shipment #" + shipment.getId() + " is measured. Total price: " + total.toPlainString() + " " + shipment.getRoute().getCurrency() + ".";
        });
    }

    @Transactional(readOnly = true)
    public List<Notification> departed(TruckDepartedEvent event) {
        String plate = truckRepository.findById(event.truckId()).map(Truck::getPlateNumber).orElse("");
        return forShipments(event.shipmentIds(), shipment -> "Your shipment #" + shipment.getId() + " left " + shipment.getRoute().getFromWarehouse().getName() + " on truck " + plate + ", going to " + shipment.getRoute().getToWarehouse().getName() + ".");
    }

    @Transactional(readOnly = true)
    public List<Notification> delayed(TruckDelayedEvent event) {
        return forShipments(event.shipmentIds(), shipment -> "Your shipment #" + shipment.getId() + " is delayed: " + event.reason());
    }

    @Transactional(readOnly = true)
    public List<Notification> arrived(TruckArrivedEvent event) {
        return forShipments(event.shipmentIds(), shipment -> "Your shipment #" + shipment.getId() + " arrived at " + shipment.getRoute().getToWarehouse().getName() + ". You can get it after payment.");
    }

    @Transactional(readOnly = true)
    public List<Notification> delivered(Long shipmentId) {
        return forShipment(shipmentId, shipment -> "Your shipment #" + shipment.getId() + " was handed over to you. Thank you!");
    }

    private List<Notification> forShipments(Set<Long> shipmentIds, Function<Shipment, String> text) {
        return shipmentIds.stream().flatMap(id -> forShipment(id, text).stream()).toList();
    }

    private List<Notification> forShipment(Long shipmentId, Function<Shipment, String> text) {
        return shipmentRepository.findById(shipmentId).filter(shipment -> shipment.getClient().getTelegramChatId() != null).map(shipment -> new Notification(shipment.getClient().getTelegramChatId(), text.apply(shipment))).stream().toList();
    }
}
