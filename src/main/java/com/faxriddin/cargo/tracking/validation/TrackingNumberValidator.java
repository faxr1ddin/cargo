package com.faxriddin.cargo.tracking.validation;

import com.faxriddin.cargo.tracking.TrackingNumbers;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TrackingNumberValidator implements ConstraintValidator<ValidTrackingNumber, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || TrackingNumbers.isValid(value);
    }
}
