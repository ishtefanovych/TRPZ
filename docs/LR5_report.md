# Лабораторна робота №5. Патерни проєктування

**Обраний шаблон:** «Command» (Команда).
**Застосування:** команди редагування тексту на формі 1 клієнта. Кожна дія (верхній регістр, нижній регістр, дублювання рядка, вставка дати й часу, «Замінити всі») — окремий клас-команда. Одна й та сама команда викликається з головного меню «Правка», з контекстного меню поля тексту, з кнопки панелі інструментів і гарячою клавішею. Команди запам'ятовують змінений фрагмент, тому їх можна скасовувати та повторювати; виконані дії записуються в журнал.

## Діаграма класів (PlantUML)

```plantuml
@startuml
interface Command {
  +getName(): String
  +canExecute(): boolean
  +execute(): boolean
  +undo()
}
abstract class TextEditCommand {
  #buffer: TextBuffer
  -start: int
  -oldText: String
  -newText: String
  #prepare(): Optional<Edit>
  +execute(): boolean
  +undo()
  #afterExecute(start, insertedText)
}
class ChangeCaseCommand
class DuplicateLineCommand
class InsertTextCommand
class ReplaceAllCommand {
  -searcher: TextSearcher
  -query: String
  -replacement: String
  +getReplacedCount(): int
}
interface TextBuffer <<Receiver>> {
  +getText(): String
  +getSelectionStart(): int
  +getSelectionEnd(): int
  +replace(start, end, text)
  +select(start, end)
}
class TextAreaBuffer
class CommandHistory <<Invoker>> {
  -undoStack: Deque<Command>
  -redoStack: Deque<Command>
  -log: List<String>
  +execute(c: Command): boolean
  +undo(): boolean
  +redo(): boolean
  +canUndo(): boolean
  +canRedo(): boolean
  +getLog(): List<String>
}
class EditorAction {
  -factory: Supplier<Command>
  +run()
  +menuItem(): MenuItem
  +contextMenuItem(): MenuItem
  +button(text): Button
  +refresh()
}
class EditorApp <<Client>>
class TextSearcher

Command <|.. TextEditCommand
TextEditCommand <|-- ChangeCaseCommand
TextEditCommand <|-- DuplicateLineCommand
TextEditCommand <|-- InsertTextCommand
TextEditCommand <|-- ReplaceAllCommand
TextEditCommand --> TextBuffer
TextBuffer <|.. TextAreaBuffer
ReplaceAllCommand --> TextSearcher
CommandHistory o--> Command
EditorAction --> CommandHistory
EditorAction ..> Command : створює
EditorApp --> EditorAction
EditorApp --> CommandHistory
EditorApp ..> TextAreaBuffer
@enduml
```

## Відповідність структурі шаблону
| Роль у шаблоні | Клас |
|---|---|
| Command | `Command`, `TextEditCommand` (спільна логіка скасування) |
| ConcreteCommand | `ChangeCaseCommand`, `DuplicateLineCommand`, `InsertTextCommand`, `ReplaceAllCommand` |
| Receiver | `TextBuffer` / `TextAreaBuffer` (поле тексту JavaFX) |
| Invoker | `CommandHistory`, а також `EditorAction` (пункти меню, кнопки, гарячі клавіші) |
| Client | `EditorApp` — створює команди та зв'язує їх з елементами інтерфейсу |

## Фрагменти коду
Інтерфейс команди (`command/Command.java`):
```java
public interface Command {
    String getName();
    default boolean canExecute() { return true; }
    boolean execute();
    void undo();
}
```
Базова команда зміни тексту (`command/TextEditCommand.java`): при першому виконанні запам'ятовує старий і новий фрагменти, що дає змогу скасовувати і повторювати команду:
```java
public final boolean execute() {
    if (newText == null) {
        Optional<Edit> edit = prepare();
        if (edit.isEmpty()) return false;
        Edit e = edit.get();
        start = e.start();
        oldText = buffer.getText().substring(e.start(), e.end());
        newText = e.replacement();
    }
    buffer.replace(start, start + oldText.length(), newText);
    afterExecute(start, newText);
    return true;
}

public final void undo() {
    buffer.replace(start, start + newText.length(), oldText);
    buffer.select(start, start + oldText.length());
}
```
Конкретна команда (`command/ChangeCaseCommand.java`):
```java
public boolean canExecute() {
    return buffer.getSelectionEnd() > buffer.getSelectionStart();
}

protected Optional<Edit> prepare() {
    String selected = buffer.getSelectedText();
    String changed = upper ? selected.toUpperCase() : selected.toLowerCase();
    return Optional.of(new Edit(buffer.getSelectionStart(), buffer.getSelectionEnd(), changed));
}
```
Ініціатор з історією (`command/CommandHistory.java`):
```java
public boolean execute(Command command) {
    if (!command.canExecute()) return false;
    boolean changed = run(command::execute);
    if (changed) {
        undoStack.push(command);
        redoStack.clear();
        log.add(command.getName());
    }
    fireChanged();
    return changed;
}

public boolean undo() {
    Command command = undoStack.pop();
    command.undo();
    redoStack.push(command);
    ...
}
```
Одна команда — три способи виклику (`client/EditorApp.java`):
```java
upperAction = action("Верхній регістр", "Ctrl+Shift+U", () -> new ChangeCaseCommand(buffer, true));
...
edit.getItems().addAll(upperAction.menuItem(), ...);              // головне меню
new ContextMenu(upperAction.contextMenuItem(), ...);              // контекстне меню
new ToolBar(upperAction.button("АБВ"), ...);                      // панель інструментів
```
Доступність кнопок і пунктів меню (`client/EditorAction.java`):
```java
public void refresh() {
    boolean disabled = !factory.get().canExecute();
    menuItems.forEach(i -> i.setDisable(disabled));
    buttons.forEach(b -> b.setDisable(disabled));
}
```

## Взаємодія з шаблоном «Strategy» (ЛР4)
Команда `ReplaceAllCommand` шукає входження через `TextSearcher`, тому «Замінити всі» працює в обраному режимі пошуку (звичайний, без урахування регістру, ціле слово, регулярний вираз) і теж може бути скасована.

## Тестування
`src/test/java/.../command/CommandHistoryTest.java` перевіряє виконання, скасування і повторення кожної команди, недоступність команди без виділення, очищення стеку повторення після нової команди, журнал і обмеження розміру історії. Для тестів використовується простий одержувач на основі рядка, без JavaFX.

## Висновки
Шаблон «Command» дозволив відокремити елементи інтерфейсу від логіки редагування: кнопка, пункт меню, контекстне меню та гаряча клавіша викликають той самий об'єкт команди, не знаючи деталей його роботи. Завдяки збереженню стану в командах реалізовано скасування/повторення та журнал дій, а нові команди додаються новим класом без змін у `CommandHistory` (принцип відкритості/закритості).
