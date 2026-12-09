package com.lab.text_editor.command;

/**
 * Одержувач (Receiver) команд: текст, з яким працюють команди редактора.
 * Інтерфейс не залежить від JavaFX, тому команди можна перевіряти модульними тестами.
 */
public interface TextBuffer {

    String getText();

    int getSelectionStart();

    int getSelectionEnd();

    /** Замінює фрагмент [start, end) на {@code text}. */
    void replace(int start, int end, String text);

    /** Виділяє фрагмент [start, end) (якщо start == end — просто ставить курсор). */
    void select(int start, int end);

    default String getSelectedText() {
        return getText().substring(getSelectionStart(), getSelectionEnd());
    }
}
