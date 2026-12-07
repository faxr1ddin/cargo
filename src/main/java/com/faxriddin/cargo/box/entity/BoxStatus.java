package com.faxriddin.cargo.box.entity;

import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;

import java.util.EnumSet;
import java.util.Set;

public enum BoxStatus {
    RECEIVED, MEASURED, LOADING, LOADED, CUSTOMS, DELAYED, IN_TRANSIT, ARRIVED, DELIVERED_TO_CLIENT, DELETED;

    public Set<BoxStatus> allowedTargets() {
        return switch (this) {
            case RECEIVED -> EnumSet.of(MEASURED, DELETED);
            case MEASURED -> EnumSet.of(LOADING, DELETED);
            case LOADING -> EnumSet.of(MEASURED, LOADED);
            case LOADED -> EnumSet.of(CUSTOMS, DELAYED, IN_TRANSIT, ARRIVED);
            case CUSTOMS -> EnumSet.of(DELAYED, IN_TRANSIT, ARRIVED);
            case DELAYED -> EnumSet.of(CUSTOMS, IN_TRANSIT, ARRIVED);
            case IN_TRANSIT -> EnumSet.of(CUSTOMS, DELAYED, ARRIVED);
            case ARRIVED -> EnumSet.of(DELIVERED_TO_CLIENT);
            case DELIVERED_TO_CLIENT, DELETED -> EnumSet.noneOf(BoxStatus.class);
        };
    }

    public boolean canMoveTo(BoxStatus status) {
        return allowedTargets().contains(status);
    }

    public boolean isFinal() {
        return allowedTargets().isEmpty();
    }

    public void requireMoveTo(BoxStatus status, String trackingNumber) {
        if (!canMoveTo(status)) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION, "Cannot move box " + trackingNumber + "from" + this + "to" + status);
        }
    }
}