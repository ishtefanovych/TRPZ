package com.lab.text_editor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Точка входу серверної частини (REST API на порту 8080). */
@SpringBootApplication
public class TextEditorApplication {

    public static void main(String[] args) {
        SpringApplication.run(TextEditorApplication.class, args);
    }
}
