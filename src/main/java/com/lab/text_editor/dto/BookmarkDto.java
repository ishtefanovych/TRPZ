package com.lab.text_editor.dto;

/** Закладка у відповідях API. */
public record BookmarkDto(Long id, Long documentId, int lineNumber, String label) {
}
