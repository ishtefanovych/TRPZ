package com.lab.text_editor.controller;

import com.lab.text_editor.dto.BookmarkDto;
import com.lab.text_editor.dto.CreateBookmarkRequest;
import com.lab.text_editor.mapper.BookmarkMapper;
import com.lab.text_editor.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** REST API закладок: /api/bookmarks. */
@RestController
@RequestMapping("/api/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {
    private final DocumentService service;
    private final BookmarkMapper mapper;

    @GetMapping
    public List<BookmarkDto> list(@RequestParam Long documentId) {
        return service.listBookmarks(documentId).stream().map(mapper::toDto).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookmarkDto create(@Valid @RequestBody CreateBookmarkRequest request) {
        return mapper.toDto(service.addBookmark(request.documentId(), request.lineNumber(), request.label()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteBookmark(id);
    }
}
