package com.cleanarchitecture.application.abstractions.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.UUID;

public final class NotEmptyUuidValidator implements ConstraintValidator<NotEmptyUuid, UUID> {

    private static final UUID EMPTY_UUID = new UUID(0, 0);

    @Override
    public boolean isValid(UUID value, ConstraintValidatorContext context) {
        return value != null && !EMPTY_UUID.equals(value);
    }
}
