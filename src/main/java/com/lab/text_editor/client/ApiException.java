package com.lab.text_editor.client;

/** Помилка, яку повернув сервер (HTTP 4xx/5xx) разом з текстом повідомлення. */
public class ApiException extends RuntimeException {
    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
