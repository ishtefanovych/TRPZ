package com.lab.text_editor.repository;

import com.lab.text_editor.entity.DocumentVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentVersionRepository extends JpaRepository<DocumentVersion, Long> {
    List<DocumentVersion> findByDocumentIdOrderBySavedAtDesc(Long documentId);

    Optional<DocumentVersion> findFirstByDocumentIdAndAutosaveTrueOrderBySavedAtDesc(Long documentId);
}
