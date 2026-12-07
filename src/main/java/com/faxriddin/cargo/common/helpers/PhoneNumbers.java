package com.faxriddin.cargo.common.helpers;

import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;

public final class PhoneNumbers {

    private PhoneNumbers() {
    }

    public static String normalize(String raw) {
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() < 9 || digits.length() > 15) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Invalid phone number");
        }
        return "+" + digits;
    }
}