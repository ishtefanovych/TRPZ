package com.lab.text_editor.controller;

import com.lab.text_editor.dto.BookmarkCreateRequest;
import com.lab.text_editor.dto.BookmarkDto;
import com.lab.text_editor.dto.DtoMapper;
import com.lab.text_editor.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookmarkController {
    private final DocumentService service;

    @GetMapping("/documents/{documentId}/bookmarks")
    public List<BookmarkDto> list(@PathVariable Long documentId) {
        return service.getBookmarks(documentId).stream().map(DtoMapper::toDto).toList();
    }

    @PostMapping("/documents/{documentId}/bookmarks")
    @ResponseStatus(HttpStatus.CREATED)
    public BookmarkDto add(@PathVariable Long documentId, @Valid @RequestBody BookmarkCreateRequest request) {
        return DtoMapper.toDto(service.addBookmark(documentId, request.lineNumber(), request.label().trim()));
    }

    @DeleteMapping("/bookmarks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteBookmark(id);
    }
}
