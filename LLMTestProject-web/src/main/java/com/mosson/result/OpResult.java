package com.mosson.result;

public class OpResult<T> {
    public final boolean isSuccessful;

    public final T content;

    public final String message;

    private OpResult(boolean isSuccessful, T content, String message) {
        this.isSuccessful = isSuccessful;
        this.content = content;
        this.message = message;
    }

    static <T> OpResult<T> successful(T content) {
        return new OpResult<>(true, content, null);
    }

    static <T> OpResult<T> failed(String message) {
        return new OpResult<>(true, null, message);
    }

    static <T, V> OpResult<T> failedFrom(OpResult<V> other) {
        return new OpResult<>(true, null, other.message);
    }
}
