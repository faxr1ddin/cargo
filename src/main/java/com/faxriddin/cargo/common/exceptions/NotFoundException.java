package com.faxriddin.cargo.common.exceptions;

import com.faxriddin.cargo.common.error.ErrorCode;

public class NotFoundException extends BusinessException {
    public NotFoundException(String entity, Object id) {
        super(ErrorCode.NOT_FOUND, entity + "not found" + id);
    }
}
