package com.lab.text_editor.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "snippets")
@Getter @Setter
@NoArgsConstructor
public class Snippet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 30)
    private String abbreviation;

    @Lob
    private String body;

    @Column(length = 30)
    private String language;

    public Snippet(String name, String abbreviation, String body, String language) {
        this.name = name;
        this.abbreviation = abbreviation;
        this.body = body;
        this.language = language;
    }
}
