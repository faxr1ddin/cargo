package com.faxriddin.cargo.tracking;

import com.faxriddin.cargo.common.error.ErrorCode;
import com.faxriddin.cargo.common.exceptions.BusinessException;
import com.faxriddin.cargo.tracking.validation.Luhn;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TrackingNumbers {

    public static final int MAX_COUNTER = 9999;

    private static final String PREFIX = "LBM";
    private static final DateTimeFormatter DATE_PART = DateTimeFormatter.ofPattern("ddMMyy");
    private static final Pattern PATTERN = Pattern.compile("^LBM-(\\d{6})-(\\d{4})-(\\d)$");

    private TrackingNumbers() {
    }

    public static String format(LocalDate date, int counter) {
        if (counter < 1 || counter > MAX_COUNTER) {
            throw new IllegalArgumentException("Counter must be between 1 and " + MAX_COUNTER);
        }
        String datePart = date.format(DATE_PART);
        String counterPart = String.format("%04d", counter);
        int check = Luhn.checkDigit(datePart + counterPart);
        return PREFIX + "-" + datePart + "-" + counterPart + "-" + check;
    }

    public static boolean isValid(String raw) {
        if (raw == null) {
            return false;
        }
        Matcher matcher = PATTERN.matcher(raw.trim().toUpperCase(Locale.ROOT));
        return matcher.matches() && Luhn.isValid(matcher.group(1) + matcher.group(2) + matcher.group(3));
    }

    public static String requireValid(String raw) {
        if (!isValid(raw)) {
            throw new BusinessException(ErrorCode.INVALID_TRUCKING_NUMBER, "Invalid tracking number");
        }
        return raw.trim().toUpperCase(Locale.ROOT);
    }
}
