package com.faxriddin.cargo.notification.listener;

import com.faxriddin.cargo.finance.events.ShipmentDeliveredEvent;
import com.faxriddin.cargo.notification.message.Notification;
import com.faxriddin.cargo.notification.message.NotificationMessages;
import com.faxriddin.cargo.notification.sender.NotificationSender;
import com.faxriddin.cargo.shipment.event.ShipmentFullyMeasuredEvent;
import com.faxriddin.cargo.shipment.event.ShipmentReceivedEvent;
import com.faxriddin.cargo.truck.events.TruckArrivedEvent;
import com.faxriddin.cargo.truck.events.TruckDelayedEvent;
import com.faxriddin.cargo.truck.events.TruckDepartedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;
import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationListener {

    private final NotificationMessages messages;
    private final NotificationSender sender;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onReceived(ShipmentReceivedEvent event) {
        deliver(() -> messages.received(event.shipmentId()));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onFullyMeasured(ShipmentFullyMeasuredEvent event) {
        deliver(() -> messages.measured(event.shipmentId()));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDeparted(TruckDepartedEvent event) {
        deliver(() -> messages.departed(event));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDelayed(TruckDelayedEvent event) {
        deliver(() -> messages.delayed(event));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onArrived(TruckArrivedEvent event) {
        deliver(() -> messages.arrived(event));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDelivered(ShipmentDeliveredEvent event) {
        deliver(() -> messages.delivered(event.shipmentId()));
    }

    private void deliver(Supplier<List<Notification>> notifications) {
        try {
            notifications.get().forEach(n -> sender.send(n.chatId(), n.text()));
        } catch (Exception e) {
            log.warn("Could not prepare the Telegram notifications: {}", e.getMessage());
        }
    }
}