package com.lab.text_editor.client;

import com.lab.text_editor.dto.DocumentDto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DocumentsForm extends BorderPane {
    private final ApiClient api;
    private final ObservableList<DocumentDto> items = FXCollections.observableArrayList();
    private final TableView<DocumentDto> table = new TableView<>(items);

    private final TextField nameField = new TextField();
    private final TextField pathField = new TextField();
    private final TextArea contentArea = new TextArea();
    private final TextField findField = new TextField();
    private final TextField replaceField = new TextField();
    private final Label status = new Label();

    public DocumentsForm(ApiClient api) {
        this.api = api;
        setPadding(new Insets(10));

        buildTable();

        nameField.setPromptText("Назва (notes.txt)");
        pathField.setPromptText("Шлях (C:/docs/notes.txt)");
        pathField.setPrefColumnCount(25);
        Button createBtn = new Button("Створити");
        createBtn.setOnAction(e -> create());
        HBox createBox = new HBox(8, new Label("Новий документ:"), nameField, pathField, createBtn);
        createBox.setPadding(new Insets(0, 0, 10, 0));
        setTop(createBox);

        Button refreshBtn = new Button("Оновити список");
        refreshBtn.setOnAction(e -> reload());
        Button deleteBtn = new Button("Видалити");
        deleteBtn.setOnAction(e -> delete());
        VBox left = new VBox(8, table, new HBox(8, refreshBtn, deleteBtn));
        VBox.setVgrow(table, Priority.ALWAYS);
        left.setPrefWidth(430);
        setLeft(left);

        contentArea.setPromptText("Виберіть документ у списку, щоб редагувати його вміст");
        contentArea.setDisable(true);
        Button saveBtn = new Button("Зберегти (нова версія)");
        saveBtn.setOnAction(e -> save());
        findField.setPromptText("Знайти");
        replaceField.setPromptText("Замінити на");
        Button replaceBtn = new Button("Замінити все");
        replaceBtn.setOnAction(e -> replaceAll());
        HBox tools = new HBox(8, saveBtn, new Separator(javafx.geometry.Orientation.VERTICAL),
                findField, replaceField, replaceBtn);
        VBox center = new VBox(8, contentArea, tools);
        VBox.setVgrow(contentArea, Priority.ALWAYS);
        center.setPadding(new Insets(0, 0, 0, 10));
        setCenter(center);

        setBottom(status);
        BorderPane.setMargin(status, new Insets(8, 0, 0, 0));

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, cur) -> show(cur));
    }

    @SuppressWarnings("unchecked")
    private void buildTable() {
        TableColumn<DocumentDto, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new javafx.beans.property.SimpleLongProperty(c.getValue().id()));
        idCol.setPrefWidth(45);
        TableColumn<DocumentDto, String> nameCol = new TableColumn<>("Назва");
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().name()));
        nameCol.setPrefWidth(130);
        TableColumn<DocumentDto, String> pathCol = new TableColumn<>("Шлях");
        pathCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().filePath()));
        pathCol.setPrefWidth(160);
        TableColumn<DocumentDto, String> modCol = new TableColumn<>("Змінено");
        modCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().modifiedAt() == null ? "" : c.getValue().modifiedAt().toString().replace('T', ' ').substring(0, 16)));
        modCol.setPrefWidth(120);
        table.getColumns().addAll(idCol, nameCol, pathCol, modCol);
        table.setPlaceholder(new Label("Документів немає"));
    }

    public void reload() {
        DocumentDto selected = table.getSelectionModel().getSelectedItem();
        Ui.async(api::listDocuments, docs -> {
            items.setAll(docs);
            if (selected != null) {
                docs.stream().filter(d -> d.id().equals(selected.id())).findFirst()
                        .ifPresent(d -> table.getSelectionModel().select(d));
            }
            status.setText("Документів: " + docs.size());
        });
    }

    private void show(DocumentDto doc) {
        if (doc == null) {
            contentArea.clear();
            contentArea.setDisable(true);
            return;
        }
        contentArea.setDisable(false);
        contentArea.setText(doc.content() == null ? "" : doc.content());
    }

    private void create() {
        String name = nameField.getText().trim();
        String path = pathField.getText().trim();
        if (name.isEmpty() || path.isEmpty()) {
            Ui.error("Введіть назву та шлях документа");
            return;
        }
        Ui.async(() -> api.createDocument(name, path), doc -> {
            nameField.clear();
            pathField.clear();
            status.setText("Створено документ «" + doc.name() + "»");
            reload();
        });
    }

    private void save() {
        DocumentDto sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Ui.error("Спочатку виберіть документ");
            return;
        }
        String text = contentArea.getText();
        Ui.async(() -> api.saveContent(sel.id(), text), doc -> {
            status.setText("Збережено «" + doc.name() + "», створено версію документа");
            reload();
        });
    }

    private void replaceAll() {
        DocumentDto sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Ui.error("Спочатку виберіть документ");
            return;
        }
        String find = findField.getText();
        if (find.isEmpty()) {
            Ui.error("Введіть текст для пошуку");
            return;
        }
        String text = contentArea.getText();
        String repl = replaceField.getText();
        Ui.async(() -> {
            api.saveContent(sel.id(), text);
            return api.replaceAll(sel.id(), find, repl);
        }, resp -> {
            contentArea.setText(resp.document().content());
            status.setText("Замін виконано: " + resp.replaced());
            reload();
        });
    }

    private void delete() {
        DocumentDto sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Ui.error("Виберіть документ для видалення");
            return;
        }
        if (!Ui.confirm("Видалити документ «" + sel.name() + "» разом із закладками та версіями?")) {
            return;
        }
        Ui.async(() -> {
            api.deleteDocument(sel.id());
            return sel.name();
        }, name -> {
            status.setText("Видалено «" + name + "»");
            reload();
        });
    }
}
