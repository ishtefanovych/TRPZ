package com.lab.text_editor.client;

import javafx.application.Application;

/**
 * Точка входу клієнта. Окремий клас потрібен, щоб JavaFX запускався з classpath
 * (клас, який успадковує Application, не можна робити головним у такому режимі).
 * Перед запуском має працювати сервер TextEditorApplication.
 */
public class ClientLauncher {
    public static void main(String[] args) {
        Application.launch(EditorApp.class, args);
    }
}
