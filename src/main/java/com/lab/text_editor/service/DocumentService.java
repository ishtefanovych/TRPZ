package com.lab.text_editor.service;

import com.lab.text_editor.entity.Bookmark;
import com.lab.text_editor.entity.Document;
import com.lab.text_editor.entity.DocumentVersion;
import com.lab.text_editor.exception.ConflictException;
import com.lab.text_editor.repository.BookmarkRepository;
import com.lab.text_editor.repository.DocumentRepository;
import com.lab.text_editor.repository.DocumentVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class DocumentService {
    private final DocumentRepository documentRepository;
    private final BookmarkRepository bookmarkRepository;
    private final DocumentVersionRepository versionRepository;

    @Transactional
    public Document createDocument(String name, String filePath) {
        if (documentRepository.findByFilePath(filePath).isPresent()) {
            throw new ConflictException("Документ зі шляхом \"" + filePath + "\" вже існує");
        }
        return documentRepository.save(new Document(name, filePath));
    }

    @Transactional(readOnly = true)
    public List<Document> findAll() {
        return documentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Document getDocument(Long id) {
        return getById(id);
    }

    @Transactional(readOnly = true)
    public Document openDocument(String filePath) {
        return documentRepository.findByFilePath(filePath)
                .orElseThrow(() -> new NoSuchElementException("Документ не знайдено: " + filePath));
    }

    @Transactional
    public Document saveDocument(Long id, String content) {
        Document doc = getById(id);
        doc.updateContent(content);
        versionRepository.save(new DocumentVersion(doc, content, false));
        return documentRepository.save(doc);
    }

    @Transactional
    public DocumentVersion autosave(Long id, String content) {
        return versionRepository.save(new DocumentVersion(getById(id), content, true));
    }

    @Transactional
    public int replaceAll(Long id, String find, String replacement) {
        Document doc = getById(id);
        int count = doc.replaceAll(find, replacement);
        documentRepository.save(doc);
        return count;
    }

    @Transactional
    public void deleteDocument(Long id) {
        documentRepository.delete(getById(id));
    }

    // ---- закладки ----

    @Transactional
    public Bookmark addBookmark(Long id, int lineNumber, String label) {
        Document doc = getById(id);
        if (bookmarkRepository.existsByDocumentIdAndLineNumber(id, lineNumber)) {
            throw new ConflictException("Закладка в рядку " + lineNumber + " вже існує");
        }
        return bookmarkRepository.save(new Bookmark(doc, lineNumber, label));
    }

    @Transactional(readOnly = true)
    public List<Bookmark> getBookmarks(Long documentId) {
        getById(documentId);
        return bookmarkRepository.findByDocumentIdOrderByLineNumber(documentId);
    }

    @Transactional
    public void deleteBookmark(Long bookmarkId) {
        Bookmark b = bookmarkRepository.findById(bookmarkId)
                .orElseThrow(() -> new NoSuchElementException("Закладка з id=" + bookmarkId + " не існує"));
        bookmarkRepository.delete(b);
    }

    private Document getById(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Документ з id=" + id + " не існує"));
    }
}
