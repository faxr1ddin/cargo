package com.faxriddin.cargo.common.exceptions;

import com.faxriddin.cargo.common.error.ErrorCode;

public class ForbiddenException extends BusinessException {
    public ForbiddenException(String message) {
        super(ErrorCode.ACCESS_DENIED, message);
    }
}
