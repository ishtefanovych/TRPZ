package com.lab.text_editor.mapper;

import com.lab.text_editor.dto.BookmarkDto;
import com.lab.text_editor.entity.Bookmark;
import org.springframework.stereotype.Component;

/** Перетворення між сутністю Bookmark та BookmarkDto. */
@Component
public class BookmarkMapper {

    public BookmarkDto toDto(Bookmark b) {
        return new BookmarkDto(b.getId(), b.getDocument().getId(), b.getLineNumber(), b.getLabel());
    }
}
