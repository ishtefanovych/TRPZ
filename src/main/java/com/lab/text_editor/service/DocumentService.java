package com.lab.text_editor.service;

import com.lab.text_editor.entity.Bookmark;
import com.lab.text_editor.entity.Document;
import com.lab.text_editor.entity.DocumentVersion;
import com.lab.text_editor.repository.BookmarkRepository;
import com.lab.text_editor.repository.DocumentRepository;
import com.lab.text_editor.repository.DocumentVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class DocumentService {
    private final DocumentRepository documentRepository;
    private final BookmarkRepository bookmarkRepository;
    private final DocumentVersionRepository versionRepository;

    public Document createDocument(String name, String filePath) {
        return documentRepository.save(new Document(name, filePath));
    }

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

    public Bookmark addBookmark(Long id, int lineNumber, String label) {
        return bookmarkRepository.save(new Bookmark(getById(id), lineNumber, label));
    }

    private Document getById(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Документ з id=" + id + " не існує"));
    }
}
