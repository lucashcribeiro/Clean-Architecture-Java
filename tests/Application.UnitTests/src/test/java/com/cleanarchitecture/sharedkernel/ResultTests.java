package com.cleanarchitecture.sharedkernel;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResultTests {

    @Test
    void failure_shouldRejectMissingError() {
        assertThatThrownBy(() -> Result.failure(null))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("error");
    }

    @Test
    void failure_shouldRejectNoneError() {
        assertThatThrownBy(() -> Result.failure(Error.NONE))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("A failure result requires an error.");
    }

    @Test
    void validationErrors_shouldIncludeTheirIndividualErrorsInEquality() {
        Error first = Error.failure("Validation.First", "First validation error");
        Error second = Error.failure("Validation.Second", "Second validation error");

        ValidationError left = new ValidationError(java.util.List.of(first));
        ValidationError equivalent = new ValidationError(java.util.List.of(first));
        ValidationError different = new ValidationError(java.util.List.of(second));

        assertThat(left)
            .isEqualTo(equivalent)
            .hasSameHashCodeAs(equivalent)
            .isNotEqualTo(different);
    }
}
