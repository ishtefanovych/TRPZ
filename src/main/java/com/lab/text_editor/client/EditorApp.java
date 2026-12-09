package com.lab.text_editor.client;

import com.lab.text_editor.dto.BookmarkDto;
import com.lab.text_editor.dto.CreateBookmarkRequest;
import com.lab.text_editor.dto.CreateDocumentRequest;
import com.lab.text_editor.dto.DocumentDto;
import com.lab.text_editor.search.SearchMatch;
import com.lab.text_editor.search.SearchStrategies;
import com.lab.text_editor.search.SearchStrategy;
import com.lab.text_editor.search.TextSearcher;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.net.ConnectException;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Клієнт текстового редактора (JavaFX) з двома формами:
 * 1 - керування документами, 2 - керування закладками.
 * Усі дані передаються на сервер через REST API (ApiClient).
 */
public class EditorApp extends Application {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final ApiClient api = new ApiClient("http://localhost:8080");
    private final ObservableList<DocumentDto> documents = FXCollections.observableArrayList();
    private final ObservableList<BookmarkDto> bookmarks = FXCollections.observableArrayList();
    private final Label status = new Label("Готово");

    // форма 1: документи
    private final TableView<DocumentDto> documentTable = new TableView<>(documents);
    private final TextField nameField = new TextField();
    private final TextField pathField = new TextField();
    private final TextField encodingField = new TextField();
    private final TextArea contentArea = new TextArea();

    // пошук у тексті (шаблон Strategy, ЛР4)
    private final TextField searchField = new TextField();
    private final ComboBox<SearchStrategy> searchModeBox = new ComboBox<>();
    private final TextSearcher searcher = new TextSearcher(SearchStrategies.all().get(0));

    // форма 2: закладки
    private final ComboBox<DocumentDto> documentBox = new ComboBox<>(documents);
    private final TextField lineField = new TextField();
    private final TextField labelField = new TextField();
    private final TableView<BookmarkDto> bookmarkTable = new TableView<>(bookmarks);
    private final TextArea previewArea = new TextArea();

    @FunctionalInterface
    private interface ThrowingSupplier<T> {
        T get() throws Exception;
    }

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane(documentsTab(), bookmarksTab());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        status.setPadding(new Insets(4, 8, 4, 8));

        BorderPane root = new BorderPane(tabs);
        root.setBottom(status);

        stage.setTitle("Текстовий редактор");
        stage.setScene(new Scene(root, 1000, 660));
        stage.show();

        refreshDocuments(null);
    }

    // =====================================================================
    // Форма 1: Документи
    // =====================================================================

    @SuppressWarnings("unchecked")
    private Tab documentsTab() {
        TableColumn<DocumentDto, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        idCol.setPrefWidth(45);

        TableColumn<DocumentDto, String> nameCol = new TableColumn<>("Назва");
        nameCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().name()));
        nameCol.setPrefWidth(140);

        TableColumn<DocumentDto, String> pathCol = new TableColumn<>("Шлях");
        pathCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().filePath()));
        pathCol.setPrefWidth(200);

        TableColumn<DocumentDto, String> dateCol = new TableColumn<>("Змінено");
        dateCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().modifiedAt() == null ? "" : c.getValue().modifiedAt().format(DATE_FORMAT)));
        dateCol.setPrefWidth(120);

        documentTable.getColumns().addAll(idCol, nameCol, pathCol, dateCol);
        documentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                loadDocument(selected.id());
            }
        });

        encodingField.setEditable(false);
        contentArea.setPromptText("Вміст документа...");
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Назва:"), nameField);
        form.addRow(1, new Label("Шлях:"), pathField);
        form.addRow(2, new Label("Кодування:"), encodingField);
        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(pathField, Priority.ALWAYS);
        GridPane.setHgrow(encodingField, Priority.ALWAYS);

        Button openFile = new Button("Відкрити файл з диска...");
        openFile.setOnAction(e -> openFromDisk());
        Button create = new Button("Створити документ");
        create.setOnAction(e -> createDocument());
        Button save = new Button("Зберегти зміни");
        save.setOnAction(e -> saveDocument());
        Button clear = new Button("Очистити форму");
        clear.setOnAction(e -> clearForm());

        Button refresh = new Button("Оновити список");
        refresh.setOnAction(e -> refreshDocuments(null));
        Button delete = new Button("Видалити документ");
        delete.setOnAction(e -> deleteDocument());

        VBox left = new VBox(8, documentTable, new HBox(8, refresh, delete));
        VBox.setVgrow(documentTable, Priority.ALWAYS);
        VBox right = new VBox(8, form, new HBox(8, openFile, create, save, clear), searchBar(), contentArea);

        SplitPane split = new SplitPane(left, right);
        split.setDividerPositions(0.45);

        BorderPane pane = new BorderPane(split);
        pane.setPadding(new Insets(10));
        return new Tab("Форма 1: Документи", pane);
    }

    /** Панель пошуку: поле запиту, вибір стратегії пошуку та кнопки. */
    private HBox searchBar() {
        searchField.setPromptText("Пошук у тексті...");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.setOnAction(e -> findNext());

        searchModeBox.getItems().setAll(SearchStrategies.all());
        searchModeBox.setValue(searchModeBox.getItems().get(0));
        searchModeBox.setConverter(new StringConverter<SearchStrategy>() {
            @Override
            public String toString(SearchStrategy s) {
                return s == null ? "" : s.getName();
            }

            @Override
            public SearchStrategy fromString(String s) {
                return null;
            }
        });
        // зміна стратегії під час роботи програми
        searchModeBox.valueProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                searcher.setStrategy(selected);
            }
        });

        Button next = new Button("Знайти далі");
        next.setOnAction(e -> findNext());
        Button all = new Button("Знайти всі");
        all.setOnAction(e -> findAll());
        return new HBox(8, searchField, searchModeBox, next, all);
    }

    private void findNext() {
        String query = searchField.getText();
        if (query.isEmpty()) {
            return;
        }
        try {
            int from = contentArea.getSelection().getEnd();
            Optional<SearchMatch> match = searcher.findNext(contentArea.getText(), query, from);
            if (match.isPresent()) {
                contentArea.requestFocus();
                contentArea.selectRange(match.get().start(), match.get().end());
                status.setText("Знайдено (" + searcher.getStrategy().getName() + ")");
            } else {
                status.setText("Нічого не знайдено");
            }
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        }
    }

    private void findAll() {
        String query = searchField.getText();
        if (query.isEmpty()) {
            return;
        }
        try {
            List<SearchMatch> matches = searcher.findAll(contentArea.getText(), query);
            status.setText("Знайдено входжень: " + matches.size());
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        }
    }

    private void loadDocument(long id) {
        async("Завантаження документа...", () -> api.getDocument(id), doc -> {
            nameField.setText(doc.name());
            pathField.setText(doc.filePath());
            encodingField.setText(doc.encoding() == null ? "" : doc.encoding());
            contentArea.setText(normalize(doc.content()));
        });
    }

    private void openFromDisk() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Оберіть текстовий файл");
        File file = chooser.showOpenDialog(documentTable.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            EncodingDetector.Result result = EncodingDetector.decode(Files.readAllBytes(file.toPath()));
            documentTable.getSelectionModel().clearSelection();
            nameField.setText(file.getName());
            pathField.setText(file.getAbsolutePath());
            encodingField.setText(result.charset().name());
            contentArea.setText(normalize(result.text()));
            status.setText("Файл прочитано, визначене кодування: " + result.charset().name());
        } catch (EncodingDetector.NotTextFileException ex) {
            showWarning("Файл «" + file.getName() + "» не є текстовим. Оберіть інший файл.");
        } catch (IOException ex) {
            showError(ex);
        }
    }

    private void createDocument() {
        String name = nameField.getText().trim();
        String path = pathField.getText().trim();
        String content = contentArea.getText();
        String encoding = encodingField.getText().trim();
        async("Створення документа...",
                () -> api.createDocument(new CreateDocumentRequest(name, path, content, encoding)),
                doc -> refreshDocuments(doc.id()));
    }

    private void saveDocument() {
        DocumentDto selected = documentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Спочатку оберіть документ у таблиці.");
            return;
        }
        String content = contentArea.getText();
        async("Збереження змін...", () -> api.updateContent(selected.id(), content),
                doc -> refreshDocuments(doc.id()));
    }

    private void deleteDocument() {
        DocumentDto selected = documentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Спочатку оберіть документ у таблиці.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Видалити документ «" + selected.name() + "» разом із закладками та версіями?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        async("Видалення документа...", () -> {
            api.deleteDocument(selected.id());
            return null;
        }, ignored -> {
            clearForm();
            refreshDocuments(null);
        });
    }

    private void clearForm() {
        documentTable.getSelectionModel().clearSelection();
        nameField.clear();
        pathField.clear();
        encodingField.clear();
        contentArea.clear();
    }

    private void refreshDocuments(Long selectId) {
        DocumentDto currentInBox = documentBox.getValue();
        Long keepBookmarkDocId = currentInBox == null ? null : currentInBox.id();
        async("Завантаження списку документів...", api::listDocuments, list -> {
            documents.setAll(list);
            if (selectId != null) {
                list.stream().filter(d -> d.id().equals(selectId)).findFirst()
                        .ifPresent(d -> documentTable.getSelectionModel().select(d));
            }
            if (keepBookmarkDocId != null) {
                list.stream().filter(d -> d.id().equals(keepBookmarkDocId)).findFirst()
                        .ifPresent(d -> documentBox.setValue(d));
            }
        });
    }

    // =====================================================================
    // Форма 2: Закладки
    // =====================================================================

    @SuppressWarnings("unchecked")
    private Tab bookmarksTab() {
        documentBox.setPromptText("Оберіть документ");
        documentBox.setPrefWidth(480);
        documentBox.setConverter(new StringConverter<DocumentDto>() {
            @Override
            public String toString(DocumentDto d) {
                return d == null ? "" : d.name() + "  (" + d.filePath() + ")";
            }

            @Override
            public DocumentDto fromString(String s) {
                return null;
            }
        });
        documentBox.valueProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                loadBookmarks(selected.id());
                loadPreview(selected.id());
            } else {
                bookmarks.clear();
                previewArea.clear();
            }
        });

        TableColumn<BookmarkDto, Integer> lineCol = new TableColumn<>("Рядок");
        lineCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().lineNumber()));
        lineCol.setPrefWidth(70);
        TableColumn<BookmarkDto, String> labelCol = new TableColumn<>("Назва закладки");
        labelCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().label() == null ? "" : c.getValue().label()));
        labelCol.setPrefWidth(200);
        bookmarkTable.getColumns().addAll(lineCol, labelCol);

        lineField.setPromptText("Номер рядка");
        lineField.setPrefWidth(110);
        labelField.setPromptText("Назва закладки");
        labelField.setPrefWidth(220);

        Button add = new Button("Додати закладку");
        add.setOnAction(e -> addBookmark());
        Button goTo = new Button("Перейти до рядка");
        goTo.setOnAction(e -> goToBookmark());
        Button delete = new Button("Видалити закладку");
        delete.setOnAction(e -> deleteBookmark());

        previewArea.setEditable(false);
        previewArea.setPromptText("Тут відображається текст обраного документа");

        VBox left = new VBox(8, bookmarkTable, new HBox(8, goTo, delete));
        VBox.setVgrow(bookmarkTable, Priority.ALWAYS);
        SplitPane split = new SplitPane(left, previewArea);
        split.setDividerPositions(0.4);

        VBox top = new VBox(8,
                new HBox(8, new Label("Документ:"), documentBox),
                new HBox(8, lineField, labelField, add));

        BorderPane pane = new BorderPane(split);
        pane.setTop(top);
        BorderPane.setMargin(split, new Insets(10, 0, 0, 0));
        pane.setPadding(new Insets(10));
        return new Tab("Форма 2: Закладки", pane);
    }

    private void loadBookmarks(long documentId) {
        async("Завантаження закладок...", () -> api.listBookmarks(documentId), list -> bookmarks.setAll(list));
    }

    private void loadPreview(long documentId) {
        async("Завантаження тексту...", () -> api.getDocument(documentId),
                doc -> previewArea.setText(normalize(doc.content())));
    }

    private void addBookmark() {
        DocumentDto doc = documentBox.getValue();
        if (doc == null) {
            showWarning("Спочатку оберіть документ.");
            return;
        }
        Integer parsed = parseLine();
        if (parsed == null) {
            return;
        }
        int line = parsed;
        String label = labelField.getText().trim();
        async("Збереження закладки...",
                () -> api.addBookmark(new CreateBookmarkRequest(doc.id(), line, label)),
                bookmark -> {
                    labelField.clear();
                    loadBookmarks(doc.id());
                });
    }

    private void goToBookmark() {
        BookmarkDto selected = bookmarkTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Спочатку оберіть закладку у списку.");
            return;
        }
        String text = previewArea.getText();
        int start = 0;
        for (int i = 1; i < selected.lineNumber(); i++) {
            int newline = text.indexOf('\n', start);
            if (newline < 0) {
                showWarning("У документі немає рядка " + selected.lineNumber() + ".");
                return;
            }
            start = newline + 1;
        }
        int end = text.indexOf('\n', start);
        if (end < 0) {
            end = text.length();
        }
        previewArea.requestFocus();
        previewArea.selectRange(start, end);
        status.setText("Перехід до рядка " + selected.lineNumber());
    }

    private void deleteBookmark() {
        BookmarkDto selected = bookmarkTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Спочатку оберіть закладку у списку.");
            return;
        }
        long documentId = selected.documentId();
        async("Видалення закладки...", () -> {
            api.deleteBookmark(selected.id());
            return null;
        }, ignored -> loadBookmarks(documentId));
    }

    private Integer parseLine() {
        try {
            return Integer.parseInt(lineField.getText().trim());
        } catch (NumberFormatException ex) {
            showWarning("Номер рядка має бути цілим числом.");
            return null;
        }
    }

    // =====================================================================
    // Допоміжні методи
    // =====================================================================

    /** Виконує виклик API у фоновому потоці, а результат передає в потік JavaFX. */
    private <T> void async(String busyText, ThrowingSupplier<T> action, Consumer<T> onSuccess) {
        status.setText(busyText);
        Task<T> task = new Task<T>() {
            @Override
            protected T call() throws Exception {
                return action.get();
            }
        };
        task.setOnSucceeded(e -> {
            status.setText("Готово");
            onSuccess.accept(task.getValue());
        });
        task.setOnFailed(e -> {
            status.setText("Помилка");
            showError(task.getException());
        });
        Thread thread = new Thread(task, "api-call");
        thread.setDaemon(true);
        thread.start();
    }

    private static String normalize(String text) {
        return text == null ? "" : text.replace("\r\n", "\n");
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void showError(Throwable ex) {
        String message;
        if (ex instanceof ApiException) {
            message = ex.getMessage();
        } else if (ex instanceof ConnectException || ex.getCause() instanceof ConnectException) {
            message = "Не вдалося підключитися до сервера. Переконайтеся, що запущено TextEditorApplication.";
        } else {
            message = String.valueOf(ex.getMessage());
        }
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
