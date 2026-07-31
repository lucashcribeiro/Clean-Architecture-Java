package com.cleanarchitecture.sharedkernel;

import java.util.Objects;

public class Error {

    public static final Error NONE = new Error("", "", ErrorType.FAILURE);
    public static final Error NULL_VALUE = new Error(
        "General.Null",
        "Null value was provided",
        ErrorType.FAILURE);

    private final String code;
    private final String description;
    private final ErrorType type;

    public Error(String code, String description, ErrorType type) {
        this.code = code;
        this.description = description;
        this.type = type;
    }

    public static Error failure(String code, String description) {
        return new Error(code, description, ErrorType.FAILURE);
    }

    public static Error notFound(String code, String description) {
        return new Error(code, description, ErrorType.NOT_FOUND);
    }

    public static Error problem(String code, String description) {
        return new Error(code, description, ErrorType.PROBLEM);
    }

    public static Error conflict(String code, String description) {
        return new Error(code, description, ErrorType.CONFLICT);
    }

    public String code() {
        return code;
    }

    public String description() {
        return description;
    }

    public ErrorType type() {
        return type;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Error error = (Error) other;
        return code.equals(error.code)
            && description.equals(error.description)
            && type == error.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, description, type);
    }

    @Override
    public String toString() {
        return "Error[code=%s, description=%s, type=%s]".formatted(code, description, type);
    }
}
