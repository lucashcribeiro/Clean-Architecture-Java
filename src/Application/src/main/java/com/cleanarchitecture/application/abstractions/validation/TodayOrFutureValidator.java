package com.cleanarchitecture.application.abstractions.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public final class TodayOrFutureValidator implements ConstraintValidator<TodayOrFuture, Instant> {

    @Override
    public boolean isValid(Instant value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        ZoneId zone = ZoneId.systemDefault();
        LocalDate dueDate = value.atZone(zone).toLocalDate();

        return !dueDate.isBefore(LocalDate.now(zone));
    }
}
