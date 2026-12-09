package com.lab.text_editor.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/**
 * Ініціатор (Invoker) шаблону «Command»: виконує команди, зберігає історію
 * для скасування/повторення та журнал виконаних дій.
 */
public class CommandHistory {

    private final int limit;
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final List<String> log = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private boolean running;

    public CommandHistory() {
        this(100);
    }

    public CommandHistory(int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("limit");
        }
        this.limit = limit;
    }

    /** Виконує команду; якщо вона змінила текст — додає її в історію скасування. */
    public boolean execute(Command command) {
        if (!command.canExecute()) {
            return false;
        }
        boolean changed = run(command::execute);
        if (changed) {
            undoStack.push(command);
            if (undoStack.size() > limit) {
                undoStack.removeLast();
            }
            redoStack.clear();
            log.add(command.getName());
        }
        fireChanged();
        return changed;
    }

    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        Command command = undoStack.pop();
        run(() -> {
            command.undo();
            return true;
        });
        redoStack.push(command);
        log.add("Скасовано: " + command.getName());
        fireChanged();
        return true;
    }

    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        Command command = redoStack.pop();
        run(command::execute);
        undoStack.push(command);
        log.add("Повторено: " + command.getName());
        fireChanged();
        return true;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public Optional<String> nextUndoName() {
        return Optional.ofNullable(undoStack.peek()).map(Command::getName);
    }

    public Optional<String> nextRedoName() {
        return Optional.ofNullable(redoStack.peek()).map(Command::getName);
    }

    /** Очищає історію (наприклад, після відкриття іншого документа або ручного редагування). */
    public void clear() {
        if (undoStack.isEmpty() && redoStack.isEmpty()) {
            return;
        }
        undoStack.clear();
        redoStack.clear();
        fireChanged();
    }

    /** Чи виконується зараз команда (щоб відрізнити зміни від команд від ручного введення). */
    public boolean isRunning() {
        return running;
    }

    public List<String> getLog() {
        return Collections.unmodifiableList(log);
    }

    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    private boolean run(java.util.function.BooleanSupplier action) {
        running = true;
        try {
            return action.getAsBoolean();
        } finally {
            running = false;
        }
    }

    private void fireChanged() {
        listeners.forEach(Runnable::run);
    }
}
