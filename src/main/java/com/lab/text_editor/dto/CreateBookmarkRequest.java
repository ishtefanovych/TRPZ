package com.lab.text_editor.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Запит на створення закладки в рядку документа. */
public record CreateBookmarkRequest(
        @NotNull(message = "Не вказано документ")
        Long documentId,

        @Min(value = 1, message = "Номер рядка має бути не менше 1")
        int lineNumber,

        @Size(max = 100, message = "Назва закладки не може бути довшою за 100 символів")
        String label) {
}
