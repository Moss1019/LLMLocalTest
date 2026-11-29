package com.mosson.result;

public class RestResult<T> {
    private T content;

    private boolean successful;

    private String message;

    public RestResult() {

    }

    private RestResult(T content, boolean successful, String message) {
        this.content = content;
        this.successful = successful;
        this.message = message;
    }

    public T getContent() {
        return content;
    }

    public void setContent(T content) {
        this.content = content;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public void setSuccessful(boolean successful) {
        this.successful = successful;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static <T> RestResult<T> success(T content) {
        return new RestResult<>(content, true, "");
    }

    public static <T> RestResult<T> failed(String message) {
        return new RestResult<>(null, false, message);
    }
}
