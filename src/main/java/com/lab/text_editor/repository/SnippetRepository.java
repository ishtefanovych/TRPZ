package com.lab.text_editor.repository;

import com.lab.text_editor.entity.Snippet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SnippetRepository extends JpaRepository<Snippet, Long> {
    Optional<Snippet> findByAbbreviation(String abbreviation);

    List<Snippet> findByLanguage(String language);
}
