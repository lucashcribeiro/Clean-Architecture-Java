package com.cleanarchitecture.application.abstractions.behaviors;

import com.cleanarchitecture.sharedkernel.Error;
import com.cleanarchitecture.sharedkernel.ErrorType;
import com.cleanarchitecture.sharedkernel.Result;
import com.cleanarchitecture.sharedkernel.ValidationError;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Validates every command (Jakarta Bean Validation constraints declared on the
 * command record) before the handler runs. Commands only — queries are not validated.
 */
@Aspect
@Order(2)
@Component
public class ValidationAspect {

    private final Validator validator;

    public ValidationAspect(Validator validator) {
        this.validator = validator;
    }

    @Around("execution(* com.cleanarchitecture.application.abstractions.messaging.CommandHandler+.handle(..))")
    public Object validate(ProceedingJoinPoint joinPoint) throws Throwable {
        Object command = joinPoint.getArgs()[0];

        Set<ConstraintViolation<Object>> violations = validator.validate(command);

        if (!violations.isEmpty()) {
            List<Error> errors = violations.stream()
                .sorted(Comparator.comparing(violation -> violation.getPropertyPath().toString()))
                .map(ValidationAspect::toError)
                .toList();

            return Result.failure(new ValidationError(errors));
        }

        return joinPoint.proceed();
    }

    private static Error toError(ConstraintViolation<Object> violation) {
        String constraint = violation.getConstraintDescriptor()
            .getAnnotation()
            .annotationType()
            .getSimpleName();
        String propertyName = displayName(violation.getPropertyPath().toString());

        return switch (constraint) {
            case "Email" -> Error.problem(
                "EmailValidator",
                "'%s' is not a valid email address.".formatted(propertyName));
            case "FutureOrPresent", "TodayOrFuture" -> Error.problem(
                "GreaterThanOrEqualValidator",
                "'%s' must be greater than or equal to '%s'.".formatted(
                    propertyName, LocalDate.now(ZoneId.systemDefault())));
            case "NotBlank", "NotEmptyUuid", "NotNull" -> Error.problem(
                "NotEmptyValidator",
                "'%s' must not be empty.".formatted(propertyName));
            case "Size" -> lengthError(violation, propertyName);
            case "InEnum" -> Error.problem(
                "EnumValidator",
                "'%s' has a range of values which does not include '%s'.".formatted(
                    propertyName, violation.getInvalidValue()));
            default -> Error.problem("%sValidator".formatted(constraint), violation.getMessage());
        };
    }

    private static Error lengthError(ConstraintViolation<Object> violation, String propertyName) {
        Map<String, Object> attributes = violation.getConstraintDescriptor().getAttributes();
        int min = (Integer) attributes.get("min");
        int max = (Integer) attributes.get("max");
        int totalLength = String.valueOf(violation.getInvalidValue()).length();

        if (max == Integer.MAX_VALUE) {
            return Error.problem(
                "MinimumLengthValidator",
                "The length of '%s' must be at least %d characters. You entered %d characters."
                    .formatted(propertyName, min, totalLength));
        }

        if (min == 0) {
            return Error.problem(
                "MaximumLengthValidator",
                "The length of '%s' must be %d characters or fewer. You entered %d characters."
                    .formatted(propertyName, max, totalLength));
        }

        return Error.problem(
            "LengthValidator",
            "'%s' must be between %d and %d characters. You entered %d characters."
                .formatted(propertyName, min, max, totalLength));
    }

    private static String displayName(String propertyPath) {
        String pascalCase = Character.toUpperCase(propertyPath.charAt(0)) + propertyPath.substring(1);
        return pascalCase.replaceAll("(?<=[a-z0-9])(?=[A-Z])", " ");
    }
}
