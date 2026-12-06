package com.lab.text_editor.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BookmarkDto(Long id, Long documentId, int lineNumber, String label) {
}
