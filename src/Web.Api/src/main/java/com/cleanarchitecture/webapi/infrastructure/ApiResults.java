package com.cleanarchitecture.webapi.infrastructure;

import com.cleanarchitecture.sharedkernel.Error;
import com.cleanarchitecture.sharedkernel.ValidationError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.util.Map;

/**
 * Translates a domain {@link Error} into an RFC 7807 ProblemDetail response.
 * The single place where error types map to HTTP status codes.
 */
public final class ApiResults {

    private ApiResults() {
    }

    public static ResponseEntity<ProblemDetail> problem(Error error) {
        HttpStatus status = switch (error.type()) {
            case VALIDATION, PROBLEM -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case FAILURE -> HttpStatus.INTERNAL_SERVER_ERROR;
        };

        ProblemDetail problemDetail = ProblemDetail.forStatus(status);
        problemDetail.setTitle(problemTitle(error));
        problemDetail.setDetail(problemDescription(error));
        problemDetail.setType(problemType(error));

        if (error instanceof ValidationError validationError) {
            problemDetail.setProperty("errors", validationError.errors().stream()
                .map(e -> Map.of(
                    "code", e.code(),
                    "description", e.description(),
                    "type", e.type().ordinal()))
                .toList());
        }

        return ResponseEntity.status(status).body(problemDetail);
    }

    private static String problemTitle(Error error) {
        return switch (error.type()) {
            case VALIDATION, PROBLEM, NOT_FOUND, CONFLICT -> error.code();
            case FAILURE -> "Server failure";
        };
    }

    private static String problemDescription(Error error) {
        return switch (error.type()) {
            case VALIDATION, PROBLEM, NOT_FOUND, CONFLICT -> error.description();
            case FAILURE -> "An unexpected error occurred";
        };
    }

    private static URI problemType(Error error) {
        String section = switch (error.type()) {
            case VALIDATION, PROBLEM -> "6.5.1";
            case NOT_FOUND -> "6.5.4";
            case CONFLICT -> "6.5.8";
            case FAILURE -> "6.6.1";
        };

        return URI.create("https://tools.ietf.org/html/rfc7231#section-%s".formatted(section));
    }
}
