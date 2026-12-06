package com.lab.text_editor.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "documents")
@Getter @Setter
@NoArgsConstructor
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, length = 500)
    private String filePath;

    @Lob
    private String content = "";

    @Column(length = 20)
    private String encoding = "UTF-8";

    @Column(length = 30)
    private String language = "plain";

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime modifiedAt = LocalDateTime.now();

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Bookmark> bookmarks = new ArrayList<>();

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentVersion> versions = new ArrayList<>();

    public Document(String name, String filePath) {
        this.name = name;
        this.filePath = filePath;
    }

    public void updateContent(String text) {
        this.content = text;
        this.modifiedAt = LocalDateTime.now();
    }

    public int replaceAll(String find, String replacement) {
        if (find == null || find.isEmpty()) return 0;
        int count = content.split(java.util.regex.Pattern.quote(find), -1).length - 1;
        if (count > 0) updateContent(content.replace(find, replacement));
        return count;
    }
}
