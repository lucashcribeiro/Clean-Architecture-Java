package com.cleanarchitecture.application.abstractions.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public final class InEnumValidator implements ConstraintValidator<InEnum, Integer> {

    private int valueCount;

    @Override
    public void initialize(InEnum constraintAnnotation) {
        valueCount = constraintAnnotation.value().getEnumConstants().length;
    }

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        return value == null || (value >= 0 && value < valueCount);
    }
}
