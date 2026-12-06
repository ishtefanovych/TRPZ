package com.lab.text_editor.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "document_versions")
@Getter @Setter
@NoArgsConstructor
public class DocumentVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    private String content;

    private LocalDateTime savedAt = LocalDateTime.now();

    @Column(name = "is_autosave")
    private boolean autosave;

    @ManyToOne(optional = false)
    @JoinColumn(name = "document_id")
    private Document document;

    public DocumentVersion(Document document, String content, boolean autosave) {
        this.document = document;
        this.content = content;
        this.autosave = autosave;
    }
}
