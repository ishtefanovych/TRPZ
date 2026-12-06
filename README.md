# Текстовий редактор

Лабораторні роботи з курсу «Технології розроблення програмного забезпечення».

## Технології
- Java 21
- Spring Boot 3, Spring Data JPA (шаблон Repository)
- Hibernate
- H2 (вбудована БД у файловому режимі)
- Lombok

## Структура
```
src/main/java/com/lab/text_editor
├── entity/       — сутності: Document, Bookmark, DocumentVersion, Snippet
├── repository/   — інтерфейси Repository (Spring Data JPA)
├── service/      — бізнес-логіка (DocumentService)
└── TextEditorApplication.java
```

## Запуск
```
./mvnw spring-boot:run
```
або запустити `TextEditorApplication` з IntelliJ IDEA.

## Лабораторні роботи
- **ЛР2** — Основи проєктування: діаграми варіантів використання, класів, структура БД, шаблон Repository.
