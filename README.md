# Текстовий редактор

Лабораторні роботи з курсу «Технології розроблення програмного забезпечення».

## Технології
- Java 21
- Spring Boot 3, Spring Data JPA (шаблон Repository)
- Hibernate
- H2 (вбудована БД у файловому режимі)
- Lombok
- Spring Web (REST API), Bean Validation
- JavaFX 21 (клієнт) + java.net.http.HttpClient, Jackson

## Структура
```
src/main/java/com/lab/text_editor
├── entity/       — сутності: Document, Bookmark, DocumentVersion, Snippet
├── repository/   — інтерфейси Repository (Spring Data JPA)
├── service/      — бізнес-логіка (DocumentService)
├── dto/          — DTO та мапінг сутність → DTO
├── controller/   — REST-контролери (DocumentController, BookmarkController)
├── exception/    — ConflictException, GlobalExceptionHandler (404/409/400)
├── client/       — JavaFX-клієнт: ApiClient, DocumentsForm, BookmarksForm, EditorApp
└── TextEditorApplication.java  — точка входу сервера
```

## Запуск
1. Сервер (порт 8080):
```
mvn spring-boot:run
```
або запустити `TextEditorApplication` з IntelliJ IDEA.

2. Клієнт (у другому терміналі, сервер має бути запущений):
```
mvn javafx:run
```
або запустити `ClientStarterGUI` з IntelliJ IDEA. Інша адреса сервера: `-Dserver.url=http://host:8080`.

## REST API
| Метод | URL | Опис |
|-------|-----|------|
| GET | /api/documents | список документів |
| GET | /api/documents/{id} | документ за id |
| POST | /api/documents | створити документ `{name, filePath}` |
| PUT | /api/documents/{id}/content | зберегти вміст (створює версію) |
| POST | /api/documents/{id}/replace | замінити в усьому тексті `{find, replacement}` |
| DELETE | /api/documents/{id} | видалити документ |
| GET | /api/documents/{id}/bookmarks | закладки документа |
| POST | /api/documents/{id}/bookmarks | додати закладку `{lineNumber, label}` |
| DELETE | /api/bookmarks/{id} | видалити закладку |

Помилки повертаються як JSON `{"message": "..."}`: 400 — валідація, 404 — не знайдено, 409 — дублікат (шлях документа / закладка в тому ж рядку).

## Лабораторні роботи
- **ЛР2** — Основи проєктування: діаграми варіантів використання, класів, структура БД, шаблон Repository.
- **ЛР3** — Основи проєктування розгортання: діаграми розгортання, компонентів, послідовностей; REST-контролери з DTO та JavaFX-клієнт із двома формами.
