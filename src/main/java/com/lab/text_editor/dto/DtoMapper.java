package com.lab.text_editor.dto;

import com.lab.text_editor.entity.Bookmark;
import com.lab.text_editor.entity.Document;

public final class DtoMapper {
    private DtoMapper() {
    }

    public static DocumentDto toDto(Document d) {
        return new DocumentDto(d.getId(), d.getName(), d.getFilePath(), d.getContent(),
                d.getEncoding(), d.getLanguage(), d.getCreatedAt(), d.getModifiedAt());
    }

    public static BookmarkDto toDto(Bookmark b) {
        return new BookmarkDto(b.getId(), b.getDocument().getId(), b.getLineNumber(), b.getLabel());
    }
}
