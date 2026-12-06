package com.lab.text_editor.dto;

import jakarta.validation.constraints.NotEmpty;

public record ReplaceRequest(
        @NotEmpty(message = "Текст для пошуку не може бути порожнім")
        String find,
        String replacement) {
}
