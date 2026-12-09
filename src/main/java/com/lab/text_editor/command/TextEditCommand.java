package com.lab.text_editor.command;

import java.util.Objects;
import java.util.Optional;

/**
 * Базовий клас для команд, що змінюють текст.
 * При першому виконанні команда обчислює зміну ({@link #prepare()}) і запам'ятовує
 * старий та новий фрагменти — це дозволяє скасовувати і повторювати її.
 */
public abstract class TextEditCommand implements Command {

    /** Зміна тексту: фрагмент [start, end) замінюється на replacement. */
    protected record Edit(int start, int end, String replacement) {
    }

    protected final TextBuffer buffer;
    private final String name;

    private int start;
    private String oldText;
    private String newText;

    protected TextEditCommand(TextBuffer buffer, String name) {
        this.buffer = Objects.requireNonNull(buffer, "buffer");
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    /** Обчислює зміну за поточним станом тексту; порожнє значення — змінювати нічого. */
    protected abstract Optional<Edit> prepare();

    @Override
    public final boolean execute() {
        if (newText == null) {
            Optional<Edit> edit = prepare();
            if (edit.isEmpty()) {
                return false;
            }
            Edit e = edit.get();
            String old = buffer.getText().substring(e.start(), e.end());
            if (old.equals(e.replacement())) {
                return false;
            }
            start = e.start();
            oldText = old;
            newText = e.replacement();
        }
        buffer.replace(start, start + oldText.length(), newText);
        afterExecute(start, newText);
        return true;
    }

    @Override
    public final void undo() {
        if (newText == null) {
            throw new IllegalStateException("Команда ще не виконувалась");
        }
        buffer.replace(start, start + newText.length(), oldText);
        buffer.select(start, start + oldText.length());
    }

    /** Що виділити після виконання. За замовчуванням — вставлений фрагмент. */
    protected void afterExecute(int start, String insertedText) {
        buffer.select(start, start + insertedText.length());
    }
}
