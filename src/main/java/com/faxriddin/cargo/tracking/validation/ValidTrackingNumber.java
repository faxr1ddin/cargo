package com.faxriddin.cargo.tracking.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = TrackingNumberValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTrackingNumber {

    String message() default "Invalid tracking number";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}