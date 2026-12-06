package com.lab.text_editor;

import com.lab.text_editor.entity.Document;
import com.lab.text_editor.repository.DocumentRepository;
import com.lab.text_editor.service.DocumentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TextEditorApplication {

    public static void main(String[] args) {
        SpringApplication.run(TextEditorApplication.class, args);
    }

    // Демонстрація роботи репозиторіїв під час запуску
    @Bean
    CommandLineRunner demo(DocumentService service, DocumentRepository documentRepository) {
        return args -> {
            String path = "C:/docs/notes.txt";
            Document doc = documentRepository.findByFilePath(path)
                    .orElseGet(() -> service.createDocument("notes.txt", path));

            service.saveDocument(doc.getId(), "Hello world! Hello editor!");
            int replaced = service.replaceAll(doc.getId(), "Hello", "Привіт");
            service.addBookmark(doc.getId(), 1, "Початок");

            System.out.println("Замін виконано: " + replaced);
            System.out.println("Документів у БД: " + documentRepository.count());
        };
    }
}
