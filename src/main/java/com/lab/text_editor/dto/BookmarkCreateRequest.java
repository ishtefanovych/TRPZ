package com.lab.text_editor.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookmarkCreateRequest(
        @Min(value = 1, message = "Номер рядка має бути не менше 1")
        int lineNumber,

        @NotBlank(message = "Назва закладки обов'язкова")
        @Size(max = 100, message = "Назва закладки максимум 100 символів")
        String label) {
}
