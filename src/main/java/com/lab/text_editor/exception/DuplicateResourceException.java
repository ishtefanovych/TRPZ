package com.lab.text_editor.exception;

/** Спроба створити об'єкт, який уже існує (дублікат шляху документа чи закладки в рядку). */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
