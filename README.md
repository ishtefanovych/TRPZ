# Текстовий редактор

Лабораторні роботи з курсу «Технології розроблення програмного забезпечення».

## Технології
- Java 21
- Spring Boot 3, Spring Data JPA (шаблон Repository), Spring Web (REST API), Bean Validation
- Hibernate
- H2 (вбудована БД у файловому режимі)
- JavaFX 21 (клієнт)
- Lombok

## Структура
```
src/main/java/com/lab/text_editor
├── entity/       — сутності: Document, Bookmark, DocumentVersion, Snippet
├── repository/   — інтерфейси Repository (Spring Data JPA)
├── service/      — бізнес-логіка (DocumentService)
├── dto/          — об'єкти передачі даних (запити та відповіді API)
├── mapper/       — перетворення Entity <-> DTO
├── controller/   — REST-контролери (DocumentController, BookmarkController)
├── exception/    — обробка помилок (GlobalExceptionHandler)
├── search/       — шаблон Strategy: пошук у тексті (SearchStrategy, TextSearcher, 4 стратегії)
├── command/      — шаблон Command: команди редагування з історією скасування/повторення
├── client/       — клієнт JavaFX з двома формами (ClientLauncher, EditorApp, ApiClient)
└── TextEditorApplication.java — точка входу сервера
```

## Запуск
1. Сервер: запустити `TextEditorApplication` (IntelliJ IDEA) або `mvn spring-boot:run`.
   REST API доступний на http://localhost:8080.
2. Клієнт: запустити `com.lab.text_editor.client.ClientLauncher` (IntelliJ IDEA).
   Сервер має бути запущений до клієнта.

## REST API
| Метод  | Адреса                         | Опис                                   |
|--------|--------------------------------|----------------------------------------|
| GET    | /api/documents                 | список документів (без вмісту)         |
| GET    | /api/documents/{id}            | документ із вмістом                    |
| POST   | /api/documents                 | створити документ                      |
| PUT    | /api/documents/{id}/content    | зберегти вміст (створюється версія)    |
| DELETE | /api/documents/{id}            | видалити документ                      |
| GET    | /api/bookmarks?documentId={id} | закладки документа                     |
| POST   | /api/bookmarks                 | додати закладку                        |
| DELETE | /api/bookmarks/{id}            | видалити закладку                      |

## Лабораторні роботи
- **ЛР2** — Основи проєктування: діаграми варіантів використання, класів, структура БД, шаблон Repository.
- **ЛР3** — Основи проєктування розгортання: діаграми розгортання, компонентів, послідовностей; REST API та клієнт JavaFX з двома формами.
- **ЛР4** — Вступ до патернів проєктування: шаблон «Strategy» (пакет `search`) — пошук у тексті документа з переключенням алгоритму (звичайний, без урахування регістру, ціле слово, регулярний вираз) на формі 1.
- **ЛР5** — Патерни проєктування: шаблон «Command» (пакет `command`) — команди редагування тексту (верхній/нижній регістр, дублювання рядка, вставка дати, «Замінити всі»), доступні з головного меню, контекстного меню, панелі інструментів і гарячих клавіш; скасування/повторення (Ctrl+Z / Ctrl+Y) та журнал команд.
