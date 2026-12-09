package com.faxriddin.cargo.truck.entity;

import com.faxriddin.cargo.box.entity.BoxStatus;
import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;

import java.util.EnumSet;
import java.util.Set;

public enum TruckStatus {
    LOADING, LOADED, CUSTOMS, DELAYED, IN_TRANSIT, ARRIVED;

    public Set<TruckStatus> allowedTargets() {
        return switch (this) {
            case LOADING -> EnumSet.of(LOADED);
            case LOADED -> EnumSet.of(CUSTOMS, DELAYED, IN_TRANSIT, ARRIVED);
            case CUSTOMS -> EnumSet.of(DELAYED, IN_TRANSIT, ARRIVED);
            case DELAYED -> EnumSet.of(CUSTOMS, IN_TRANSIT, ARRIVED);
            case IN_TRANSIT -> EnumSet.of(CUSTOMS, DELAYED, ARRIVED);
            case ARRIVED -> EnumSet.noneOf(TruckStatus.class);
        };
    }

    public boolean canMoveTo(TruckStatus status) {
        return allowedTargets().contains(status);
    }

    public void requireMoveTo(TruckStatus status, String plateNumber) {
        if (!canMoveTo(status)) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION, "Cannot move truck " + plateNumber + "from" + this + "to" + status);
        }
    }

    public BoxStatus boxStatus() {
        return BoxStatus.valueOf(name());
    }
}

