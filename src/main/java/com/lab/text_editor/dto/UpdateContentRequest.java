package com.lab.text_editor.dto;

import jakarta.validation.constraints.NotNull;

/** Запит на збереження нового вмісту документа. */
public record UpdateContentRequest(
        @NotNull(message = "Вміст документа обов'язковий")
        String content) {
}
