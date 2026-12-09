package com.lab.text_editor.dto;

import java.time.LocalDateTime;

/** Документ у відповідях API. У списку документів поле content не заповнюється (null). */
public record DocumentDto(
        Long id,
        String name,
        String filePath,
        String content,
        String encoding,
        String language,
        LocalDateTime modifiedAt) {
}
