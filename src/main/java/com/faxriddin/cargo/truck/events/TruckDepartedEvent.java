package com.faxriddin.cargo.truck.events;

import java.util.Set;

public record TruckDepartedEvent(Long truckId, Set<Long> shipmentIds) {
}
