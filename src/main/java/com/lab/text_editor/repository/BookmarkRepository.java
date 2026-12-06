package com.lab.text_editor.repository;

import com.lab.text_editor.entity.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    List<Bookmark> findByDocumentIdOrderByLineNumber(Long documentId);

    boolean existsByDocumentIdAndLineNumber(Long documentId, int lineNumber);
}
