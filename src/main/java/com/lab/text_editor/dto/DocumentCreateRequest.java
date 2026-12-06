package com.lab.text_editor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DocumentCreateRequest(
        @NotBlank(message = "Назва документа обов'язкова")
        @Size(max = 255, message = "Назва занадто довга")
        String name,

        @NotBlank(message = "Шлях до файлу обов'язковий")
        @Size(max = 500, message = "Шлях занадто довгий")
        String filePath) {
}
