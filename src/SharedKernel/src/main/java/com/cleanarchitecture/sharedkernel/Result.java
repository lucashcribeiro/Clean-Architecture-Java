package com.cleanarchitecture.sharedkernel;

import java.util.Objects;
import java.util.function.Function;

public class Result<TValue> {

    private final TValue value;
    private final boolean success;
    private final Error error;

    private Result(TValue value, boolean success, Error error) {
        this.value = value;
        this.success = success;
        this.error = error;
    }

    public static Result<Void> success() {
        return new Result<>(null, true, Error.NONE);
    }

    public static <T> Result<T> success(T value) {
        return new Result<>(value, true, Error.NONE);
    }

    public static <T> Result<T> failure(Error error) {
        Objects.requireNonNull(error, "error");
        if (Error.NONE.equals(error)) {
            throw new IllegalArgumentException("A failure result requires an error.");
        }
        return new Result<>(null, false, error);
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isFailure() {
        return !success;
    }

    public Error getError() {
        return error;
    }

    public TValue getValue() {
        if (!success) {
            throw new IllegalStateException("The value of a failure result can't be accessed.");
        }
        return value;
    }

    public <R> R match(Function<TValue, R> onSuccess, Function<Error, R> onFailure) {
        return success ? onSuccess.apply(value) : onFailure.apply(error);
    }
}
