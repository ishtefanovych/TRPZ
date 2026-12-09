package com.lab.text_editor.service;

import com.lab.text_editor.entity.Bookmark;
import com.lab.text_editor.entity.Document;
import com.lab.text_editor.entity.DocumentVersion;
import com.lab.text_editor.exception.DuplicateResourceException;
import com.lab.text_editor.repository.BookmarkRepository;
import com.lab.text_editor.repository.DocumentRepository;
import com.lab.text_editor.repository.DocumentVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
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

    public Document createDocument(String name, String filePath) {
        return createDocument(name, filePath, null, null);
    }

    @Transactional
    public Document createDocument(String name, String filePath, String content, String encoding) {
        if (documentRepository.findByFilePath(filePath).isPresent()) {
            throw new DuplicateResourceException("Документ зі шляхом «" + filePath + "» уже існує");
        }
        Document doc = new Document(name, filePath);
        if (encoding != null && !encoding.isBlank()) {
            doc.setEncoding(encoding.trim());
        }
        if (content != null) {
            doc.updateContent(content);
        }
        Document saved = documentRepository.save(doc);
        if (content != null && !content.isEmpty()) {
            versionRepository.save(new DocumentVersion(saved, content, false));
        }
        return saved;
    }

    public Document openDocument(String filePath) {
        return documentRepository.findByFilePath(filePath)
                .orElseThrow(() -> new NoSuchElementException("Документ не знайдено: " + filePath));
    }

    @Transactional(readOnly = true)
    public List<Document> listDocuments() {
        return documentRepository.findAll(Sort.by(Sort.Direction.DESC, "modifiedAt"));
    }

    @Transactional(readOnly = true)
    public Document getDocument(Long id) {
        return getById(id);
    }

    @Transactional
    public Document saveDocument(Long id, String content) {
        Document doc = getById(id);
        doc.updateContent(content);
        versionRepository.save(new DocumentVersion(doc, content, false));
        return documentRepository.save(doc);
    }

    public DocumentVersion autosave(Long id, String content) {
        return versionRepository.save(new DocumentVersion(getById(id), content, true));
    }

    @Transactional
    public void deleteDocument(Long id) {
        documentRepository.delete(getById(id));
    }

    @Transactional
    public int replaceAll(Long id, String find, String replacement) {
        Document doc = getById(id);
        int count = doc.replaceAll(find, replacement);
        documentRepository.save(doc);
        return count;
    }

    @Transactional(readOnly = true)
    public List<Bookmark> listBookmarks(Long documentId) {
        getById(documentId);
        return bookmarkRepository.findByDocumentIdOrderByLineNumber(documentId);
    }

    @Transactional
    public Bookmark addBookmark(Long id, int lineNumber, String label) {
        if (lineNumber < 1) {
            throw new IllegalArgumentException("Номер рядка має бути не менше 1");
        }
        Document doc = getById(id);
        if (bookmarkRepository.existsByDocumentIdAndLineNumber(id, lineNumber)) {
            throw new DuplicateResourceException("Закладка в рядку " + lineNumber + " уже існує");
        }
        return bookmarkRepository.save(new Bookmark(doc, lineNumber, label));
    }

    @Transactional
    public void deleteBookmark(Long bookmarkId) {
        if (!bookmarkRepository.existsById(bookmarkId)) {
            throw new NoSuchElementException("Закладка з id=" + bookmarkId + " не існує");
        }
        bookmarkRepository.deleteById(bookmarkId);
    }

    private Document getById(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Документ з id=" + id + " не існує"));
    }
}
