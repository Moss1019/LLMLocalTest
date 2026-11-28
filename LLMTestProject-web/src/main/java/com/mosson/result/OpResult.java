package com.mosson.result;

public class OpResult<T> {
    private final T content;

    private final boolean isValid;

    private final boolean isInternalError;

    private final String errorMessage;

    private OpResult(T content, boolean isValid, boolean isInternalError, String errorMessage) {
        this.content = content;
        this.isValid = isValid;
        this.isInternalError = isInternalError;
        this.errorMessage = errorMessage;
    }

    public T getContent() {
        return content;
    }

    public boolean isValid() {
        return isValid;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public static <T> OpResult<T> successful(T data) {
        return new OpResult<>(data, true, false, "");
    }

    public static <T> OpResult<T> failed(String errorMessage) {
        return new OpResult<>(null, false, false, errorMessage);
    }

    public static <T> OpResult<T> failed(Exception ex) {
        return new OpResult<>(null, false, true, ex.getMessage());
    }

    public static <T, R> OpResult<R> failed(OpResult<T> other) {
        return new OpResult<>(null, other.isValid, other.isInternalError, other.errorMessage);
    }

    public static <R> OpResult<R> convert(OpResult<R> other) {
        return new OpResult<>(other.content, other.isValid, other.isInternalError, other.errorMessage);
    }
}
