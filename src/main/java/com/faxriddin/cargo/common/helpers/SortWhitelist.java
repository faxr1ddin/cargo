package com.faxriddin.cargo.common.helpers;

import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import org.springframework.data.domain.Pageable;

import java.util.Set;

public final class SortWhitelist {

    private SortWhitelist() {
    }

    public static void check(Pageable pageable, Set<String> allowedFields) {
        pageable.getSort().forEach(order -> {
            if (!allowedFields.contains(order.getProperty())) {
                throw new BusinessException(ErrorCode.BAD_REQUEST,
                        "Cannot sort by: " + order.getProperty());
            }
        });
    }
}