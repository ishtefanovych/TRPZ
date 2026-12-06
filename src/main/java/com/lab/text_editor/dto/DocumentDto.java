package com.lab.text_editor.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DocumentDto(
        Long id,
        String name,
        String filePath,
        String content,
        String encoding,
        String language,
        LocalDateTime createdAt,
        LocalDateTime modifiedAt) {

    @Override
    public String toString() {
        return name;
    }
}
