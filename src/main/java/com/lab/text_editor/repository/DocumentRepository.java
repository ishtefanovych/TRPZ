package com.lab.text_editor.repository;

import com.lab.text_editor.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    Optional<Document> findByFilePath(String filePath);

    List<Document> findTop10ByOrderByModifiedAtDesc();
}
