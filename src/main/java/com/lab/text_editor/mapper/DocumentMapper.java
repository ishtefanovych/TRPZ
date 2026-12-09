package com.lab.text_editor.mapper;

import com.lab.text_editor.dto.DocumentDto;
import com.lab.text_editor.entity.Document;
import org.springframework.stereotype.Component;

/** Перетворення між сутністю Document та DocumentDto. */
@Component
public class DocumentMapper {

    public DocumentDto toDto(Document d) {
        return new DocumentDto(d.getId(), d.getName(), d.getFilePath(), d.getContent(),
                d.getEncoding(), d.getLanguage(), d.getModifiedAt());
    }

    /** Скорочена форма для списків: без вмісту документа. */
    public DocumentDto toSummaryDto(Document d) {
        return new DocumentDto(d.getId(), d.getName(), d.getFilePath(), null,
                d.getEncoding(), d.getLanguage(), d.getModifiedAt());
    }
}
