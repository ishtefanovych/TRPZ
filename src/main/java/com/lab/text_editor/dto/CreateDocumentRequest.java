package com.lab.text_editor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Запит на створення документа. content та encoding необов'язкові. */
public record CreateDocumentRequest(
        @NotBlank(message = "Назва документа обов'язкова")
        @Size(max = 255, message = "Назва документа не може бути довшою за 255 символів")
        String name,

        @NotBlank(message = "Шлях до файлу обов'язковий")
        @Size(max = 500, message = "Шлях до файлу не може бути довшим за 500 символів")
        String filePath,

        String content,

        @Size(max = 20, message = "Назва кодування не може бути довшою за 20 символів")
        String encoding) {
}
