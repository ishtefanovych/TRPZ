# Лабораторна робота №4. Вступ до патернів проєктування

**Обраний шаблон:** «Strategy» (Стратегія).
**Застосування:** пошук тексту в документі на формі 1 клієнта. Алгоритм пошуку (звичайний, без урахування регістру, ціле слово, регулярний вираз) обирається користувачем і підміняється під час роботи програми без зміни коду клієнта.

## Діаграма класів (PlantUML)

```plantuml
@startuml
interface SearchStrategy {
  +getName(): String
  +find(text: String, query: String, from: int): Optional<SearchMatch>
}
class TextSearcher <<Context>> {
  -strategy: SearchStrategy
  +setStrategy(s: SearchStrategy)
  +findNext(text, query, from): Optional<SearchMatch>
  +findAll(text, query): List<SearchMatch>
}
class PlainTextSearch
class CaseInsensitiveSearch
class WholeWordSearch
class RegexSearch
class SearchMatch <<record>> { start: int; end: int }
class EditorApp

TextSearcher o--> SearchStrategy
SearchStrategy <|.. PlainTextSearch
SearchStrategy <|.. CaseInsensitiveSearch
SearchStrategy <|.. WholeWordSearch
SearchStrategy <|.. RegexSearch
SearchStrategy ..> SearchMatch
EditorApp --> TextSearcher
@enduml
```

## Відповідність структурі шаблону
| Роль у шаблоні | Клас |
|---|---|
| Strategy | `SearchStrategy` |
| ConcreteStrategy | `PlainTextSearch`, `CaseInsensitiveSearch`, `WholeWordSearch`, `RegexSearch` |
| Context | `TextSearcher` |
| Client | `EditorApp` (форма 1) |

## Фрагменти коду
Інтерфейс стратегії (`search/SearchStrategy.java`):
```java
public interface SearchStrategy {
    String getName();
    Optional<SearchMatch> find(String text, String query, int from);
}
```
Контекст (`search/TextSearcher.java`):
```java
public class TextSearcher {
    private SearchStrategy strategy;
    public void setStrategy(SearchStrategy strategy) { this.strategy = Objects.requireNonNull(strategy); }
    public Optional<SearchMatch> findNext(String text, String query, int from) {
        Optional<SearchMatch> match = strategy.find(text, query, from);
        if (match.isEmpty() && from > 0) match = strategy.find(text, query, 0);
        return match;
    }
}
```
Підміна стратегії в клієнті (`client/EditorApp.java`):
```java
searchModeBox.valueProperty().addListener((obs, oldValue, selected) -> {
    if (selected != null) searcher.setStrategy(selected);
});
```
Одна з конкретних стратегій (`search/WholeWordSearch.java`):
```java
Pattern pattern = Pattern.compile("(?<![\\p{L}\\p{N}_])" + Pattern.quote(query) + "(?![\\p{L}\\p{N}_])",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
```

## Тестування
`src/test/java/.../search/TextSearcherTest.java` перевіряє кожну стратегію, підміну стратегії на льоту, циклічний пошук і помилку некоректного регулярного виразу.

## Висновки
Шаблон «Strategy» дозволив винести алгоритми пошуку в окремі взаємозамінні класи. Нові режими додаються новим класом, а `TextSearcher` та інтерфейс користувача не змінюються (принцип відкритості/закритості).
