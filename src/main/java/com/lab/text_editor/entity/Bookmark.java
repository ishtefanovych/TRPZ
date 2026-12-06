package com.lab.text_editor.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bookmarks")
@Getter @Setter
@NoArgsConstructor
public class Bookmark {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int lineNumber;

    @Column(length = 100)
    private String label;

    @ManyToOne(optional = false)
    @JoinColumn(name = "document_id")
    private Document document;

    public Bookmark(Document document, int lineNumber, String label) {
        this.document = document;
        this.lineNumber = lineNumber;
        this.label = label;
    }
}
