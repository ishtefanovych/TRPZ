package com.lab.text_editor.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateContentRequest(
        @NotNull(message = "Вміст документа обов'язковий")
        String content) {
}
