package com.cleanarchitecture.sharedkernel;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

public final class ValidationError extends Error {

    private final List<Error> errors;

    public ValidationError(List<Error> errors) {
        super(
            "Validation.General",
            "One or more validation errors occurred",
            ErrorType.VALIDATION);
        this.errors = List.copyOf(errors);
    }

    public List<Error> errors() {
        return errors;
    }

    public static ValidationError fromResults(Collection<? extends Result<?>> results) {
        return new ValidationError(results.stream()
            .filter(Result::isFailure)
            .map(Result::getError)
            .toList());
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ValidationError validationError) || !super.equals(other)) {
            return false;
        }
        return errors.equals(validationError.errors);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), errors);
    }
}
