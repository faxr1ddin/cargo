package com.faxriddin.cargo.truck.events;

import java.util.Set;

public record TruckArrivedEvent(Long truckId, Set<Long> shipmentIds) {
}
