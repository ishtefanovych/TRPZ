package com.lab.text_editor.client;

/** Помилка звернення до REST API (повідомлення призначене для показу користувачу). */
public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}
