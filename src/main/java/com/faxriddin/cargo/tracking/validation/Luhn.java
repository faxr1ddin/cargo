package com.faxriddin.cargo.tracking.validation;

public final class Luhn {

    private Luhn() {
    }

    public static int checkDigit(String payload) {
        return (10 - sum(payload, true) % 10) % 10;
    }

    public static boolean isValid(String numberWithCheckDigit) {
        if (numberWithCheckDigit == null || numberWithCheckDigit.isEmpty()) {
            return false;
        }
        return sum(numberWithCheckDigit, false) % 10 == 0;
    }

    private static int sum(String digits, boolean doubleFirst) {
        int sum = 0;
        boolean doubleIt = doubleFirst;
        for (int i = digits.length() - 1; i >= 0; i--) {
            char ch = digits.charAt(i);
            if (ch < '0' || ch > '9') {
                throw new IllegalArgumentException("Only digits are allowed: " + digits);
            }
            int digit = ch - '0';
            if (doubleIt) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleIt = !doubleIt;
        }
        return sum;
    }
}