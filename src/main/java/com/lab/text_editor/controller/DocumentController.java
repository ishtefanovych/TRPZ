package com.lab.text_editor.controller;

import com.lab.text_editor.dto.CreateDocumentRequest;
import com.lab.text_editor.dto.DocumentDto;
import com.lab.text_editor.dto.UpdateContentRequest;
import com.lab.text_editor.mapper.DocumentMapper;
import com.lab.text_editor.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** REST API документів: /api/documents. */
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {
    private final DocumentService service;
    private final DocumentMapper mapper;

    @GetMapping
    public List<DocumentDto> list() {
        return service.listDocuments().stream().map(mapper::toSummaryDto).toList();
    }

    @GetMapping("/{id}")
    public DocumentDto get(@PathVariable Long id) {
        return mapper.toDto(service.getDocument(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto create(@Valid @RequestBody CreateDocumentRequest request) {
        return mapper.toDto(service.createDocument(
                request.name().trim(), request.filePath().trim(), request.content(), request.encoding()));
    }

    @PutMapping("/{id}/content")
    public DocumentDto updateContent(@PathVariable Long id, @Valid @RequestBody UpdateContentRequest request) {
        return mapper.toDto(service.saveDocument(id, request.content()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteDocument(id);
    }
}
