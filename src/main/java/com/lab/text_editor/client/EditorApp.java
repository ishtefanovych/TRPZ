package com.lab.text_editor.client;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class EditorApp extends Application {
    private static final String DEFAULT_SERVER = "http://localhost:8080";

    @Override
    public void start(Stage stage) {
        String server = System.getProperty("server.url", DEFAULT_SERVER);
        ApiClient api = new ApiClient(server);

        DocumentsForm documentsForm = new DocumentsForm(api);
        BookmarksForm bookmarksForm = new BookmarksForm(api);

        Tab docsTab = new Tab("Управління документами", documentsForm);
        Tab bookmarksTab = new Tab("Управління закладками", bookmarksForm);
        docsTab.setClosable(false);
        bookmarksTab.setClosable(false);

        TabPane tabs = new TabPane(docsTab, bookmarksTab);
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, old, cur) -> {
            if (cur == docsTab) documentsForm.reload();
            if (cur == bookmarksTab) bookmarksForm.reload();
        });

        stage.setTitle("Текстовий редактор — клієнт (" + server + ")");
        stage.setScene(new Scene(tabs, 960, 560));
        stage.show();

        documentsForm.reload();
    }
}
