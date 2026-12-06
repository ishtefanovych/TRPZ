package com.lab.text_editor.client;

import com.lab.text_editor.dto.BookmarkDto;
import com.lab.text_editor.dto.DocumentDto;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class BookmarksForm extends BorderPane {
    private final ApiClient api;
    private final ComboBox<DocumentDto> documentBox = new ComboBox<>();
    private final ObservableList<BookmarkDto> bookmarks = FXCollections.observableArrayList();
    private final TableView<BookmarkDto> table = new TableView<>(bookmarks);
    private final TextArea textArea = new TextArea();
    private final TextField lineField = new TextField();
    private final TextField labelField = new TextField();
    private final Label status = new Label();

    public BookmarksForm(ApiClient api) {
        this.api = api;
        setPadding(new Insets(10));

        documentBox.setPromptText("Виберіть документ");
        documentBox.setPrefWidth(300);
        documentBox.valueProperty().addListener((obs, old, cur) -> onDocumentSelected(cur));
        Button refreshBtn = new Button("Оновити");
        refreshBtn.setOnAction(e -> reload());
        HBox top = new HBox(8, new Label("Документ:"), documentBox, refreshBtn);
        top.setPadding(new Insets(0, 0, 10, 0));
        setTop(top);

        TableColumn<BookmarkDto, Number> lineCol = new TableColumn<>("Рядок");
        lineCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().lineNumber()));
        lineCol.setPrefWidth(70);
        TableColumn<BookmarkDto, String> labelCol = new TableColumn<>("Назва");
        labelCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().label()));
        labelCol.setPrefWidth(190);
        table.getColumns().add(lineCol);
        table.getColumns().add(labelCol);
        table.setPlaceholder(new Label("Закладок немає"));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, cur) -> {
            if (cur != null) goToLine(cur.lineNumber());
        });

        Button deleteBtn = new Button("Видалити закладку");
        deleteBtn.setOnAction(e -> delete());
        VBox left = new VBox(8, table, deleteBtn);
        VBox.setVgrow(table, Priority.ALWAYS);
        left.setPrefWidth(290);
        setLeft(left);

        textArea.setEditable(false);
        textArea.setPromptText("Текст документа");
        BorderPane.setMargin(textArea, new Insets(0, 0, 0, 10));
        setCenter(textArea);

        lineField.setPromptText("Рядок");
        lineField.setPrefColumnCount(5);
        labelField.setPromptText("Назва закладки");
        Button cursorBtn = new Button("Рядок курсора");
        cursorBtn.setOnAction(e -> lineField.setText(String.valueOf(cursorLine())));
        Button addBtn = new Button("Додати закладку");
        addBtn.setOnAction(e -> add());
        HBox bottom = new HBox(8, new Label("Нова закладка:"), lineField, cursorBtn, labelField, addBtn);
        VBox bottomBox = new VBox(6, bottom, status);
        bottomBox.setPadding(new Insets(10, 0, 0, 0));
        setBottom(bottomBox);
    }

    public void reload() {
        DocumentDto current = documentBox.getValue();
        Ui.async(api::listDocuments, docs -> {
            documentBox.getItems().setAll(docs);
            if (current != null) {
                docs.stream().filter(d -> d.id().equals(current.id())).findFirst()
                        .ifPresent(documentBox::setValue);
            }
        });
    }

    private void onDocumentSelected(DocumentDto doc) {
        bookmarks.clear();
        if (doc == null) {
            textArea.clear();
            return;
        }
        textArea.setText(doc.content() == null ? "" : doc.content());
        loadBookmarks(doc.id());
    }

    private void loadBookmarks(long documentId) {
        Ui.async(() -> api.listBookmarks(documentId), list -> {
            bookmarks.setAll(list);
            status.setText("Закладок: " + list.size());
        });
    }

    private void add() {
        DocumentDto doc = documentBox.getValue();
        if (doc == null) {
            Ui.error("Спочатку виберіть документ");
            return;
        }
        int line;
        try {
            line = Integer.parseInt(lineField.getText().trim());
        } catch (NumberFormatException e) {
            Ui.error("Номер рядка має бути цілим числом");
            return;
        }
        int total = lineCount();
        if (line < 1 || line > total) {
            Ui.error("У документі рядків: " + total + ". Вкажіть номер від 1 до " + total);
            return;
        }
        String label = labelField.getText().trim();
        if (label.isEmpty()) {
            Ui.error("Введіть назву закладки");
            return;
        }
        Ui.async(() -> api.addBookmark(doc.id(), line, label), b -> {
            labelField.clear();
            status.setText("Закладку «" + b.label() + "» додано до рядка " + b.lineNumber());
            loadBookmarks(doc.id());
        });
    }

    private void delete() {
        BookmarkDto sel = table.getSelectionModel().getSelectedItem();
        DocumentDto doc = documentBox.getValue();
        if (sel == null || doc == null) {
            Ui.error("Виберіть закладку для видалення");
            return;
        }
        Ui.async(() -> {
            api.deleteBookmark(sel.id());
            return sel.label();
        }, label -> {
            status.setText("Закладку «" + label + "» видалено");
            loadBookmarks(doc.id());
        });
    }

    // ---- робота з рядками тексту ----

    private int lineCount() {
        String text = textArea.getText();
        return text.isEmpty() ? 1 : text.split("\n", -1).length;
    }

    private int cursorLine() {
        int caret = Math.min(textArea.getCaretPosition(), textArea.getText().length());
        int line = 1;
        String text = textArea.getText();
        for (int i = 0; i < caret; i++) {
            if (text.charAt(i) == '\n') line++;
        }
        return line;
    }

    /** Виділяє у тексті рядок з номером {@code line} (нумерація з 1). */
    private void goToLine(int line) {
        String text = textArea.getText();
        int start = 0;
        for (int current = 1; current < line; current++) {
            int nl = text.indexOf('\n', start);
            if (nl < 0) {
                status.setText("Рядка " + line + " у поточному тексті немає");
                return;
            }
            start = nl + 1;
        }
        int end = text.indexOf('\n', start);
        if (end < 0) end = text.length();
        textArea.requestFocus();
        textArea.selectRange(start, end);
        status.setText("Перехід до рядка " + line);
    }
}
