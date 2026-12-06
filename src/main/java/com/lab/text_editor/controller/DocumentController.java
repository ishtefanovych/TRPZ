package com.lab.text_editor.controller;

import com.lab.text_editor.dto.*;
import com.lab.text_editor.entity.Document;
import com.lab.text_editor.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {
    private final DocumentService service;

    @GetMapping
    public List<DocumentDto> list() {
        return service.findAll().stream().map(DtoMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public DocumentDto get(@PathVariable Long id) {
        return DtoMapper.toDto(service.getDocument(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto create(@Valid @RequestBody DocumentCreateRequest request) {
        return DtoMapper.toDto(service.createDocument(request.name().trim(), request.filePath().trim()));
    }

    @PutMapping("/{id}/content")
    public DocumentDto save(@PathVariable Long id, @RequestBody DocumentContentRequest request) {
        String content = request.content() == null ? "" : request.content();
        return DtoMapper.toDto(service.saveDocument(id, content));
    }

    @PostMapping("/{id}/replace")
    public ReplaceResponse replaceAll(@PathVariable Long id, @Valid @RequestBody ReplaceRequest request) {
        String replacement = request.replacement() == null ? "" : request.replacement();
        int count = service.replaceAll(id, request.find(), replacement);
        Document doc = service.getDocument(id);
        return new ReplaceResponse(count, DtoMapper.toDto(doc));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteDocument(id);
    }
}
