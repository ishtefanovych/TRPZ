package com.lab.text_editor.client;

import com.lab.text_editor.command.Command;
import com.lab.text_editor.command.CommandHistory;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCombination;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;


public class EditorAction {

    private final String title;
    private final KeyCombination accelerator;
    private final Supplier<Command> factory;
    private final CommandHistory history;
    private final BiConsumer<Command, Boolean> afterRun;
    private final Consumer<String> onError;
    private final List<MenuItem> menuItems = new ArrayList<>();
    private final List<Button> buttons = new ArrayList<>();

    public EditorAction(String title, KeyCombination accelerator, Supplier<Command> factory,
                        CommandHistory history, BiConsumer<Command, Boolean> afterRun,
                        Consumer<String> onError) {
        this.title = title;
        this.accelerator = accelerator;
        this.factory = factory;
        this.history = history;
        this.afterRun = afterRun;
        this.onError = onError;
    }

    public void run() {
        Command command = factory.get();
        try {
            boolean changed = history.execute(command);
            afterRun.accept(command, changed);
        } catch (IllegalArgumentException ex) {
            onError.accept(ex.getMessage());
        }
    }

    public MenuItem menuItem() {
        MenuItem item = contextMenuItem();
        if (accelerator != null) {
            item.setAccelerator(accelerator);
        }
        return item;
    }

    public MenuItem contextMenuItem() {
        MenuItem item = new MenuItem(title);
        item.setOnAction(e -> run());
        menuItems.add(item);
        return item;
    }

    public Button button(String text) {
        Button button = new Button(text);
        if (accelerator != null) {
            button.setTooltip(new javafx.scene.control.Tooltip(title + " (" + accelerator.getDisplayText() + ")"));
        }
        button.setOnAction(e -> run());
        buttons.add(button);
        return button;
    }

    public void refresh() {
        boolean disabled = !factory.get().canExecute();
        menuItems.forEach(i -> i.setDisable(disabled));
        buttons.forEach(b -> b.setDisable(disabled));
    }
}
