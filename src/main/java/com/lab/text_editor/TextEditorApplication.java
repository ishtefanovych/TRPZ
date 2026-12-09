package com.lab.text_editor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входу серверної частини (Spring Boot, REST API на порту 8080).
 * Клієнт з графічним інтерфейсом запускається окремо: com.lab.text_editor.client.ClientLauncher.
 */
@SpringBootApplication
public class TextEditorApplication {

    public static void main(String[] args) {
        SpringApplication.run(TextEditorApplication.class, args);
    }
}
