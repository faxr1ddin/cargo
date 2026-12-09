package com.faxriddin.cargo.truck.events;

import java.util.Set;

public record TruckDelayedEvent(Long truckId, String reason, Set<Long> shipmentIds) {
}
