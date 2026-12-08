package com.faxriddin.cargo.shipment.entity;

import com.faxriddin.cargo.box.entity.BoxStatus;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

public enum ShipmentStatus {
    RECEIVED, MEASURED, LOADING, LOADED, CUSTOMS, DELAYED, IN_TRANSIT, ARRIVED, DELIVERED_TO_CLIENT, DELETED, PARTLY_DELIVERED, MIXED;

    public static ShipmentStatus of(Collection<BoxStatus> boxStatuses) {
        Set<BoxStatus> active = boxStatuses.stream().filter(status -> status != BoxStatus.DELETED).collect(Collectors.toSet());

        if (active.isEmpty()) {
            return DELETED;
        }

        if (active.size() == 1) {
            return valueOf(active.iterator().next().name());
        }

        if (active.contains(BoxStatus.DELIVERED_TO_CLIENT)) {
            return PARTLY_DELIVERED;
        }
        return MIXED;
    }

}
