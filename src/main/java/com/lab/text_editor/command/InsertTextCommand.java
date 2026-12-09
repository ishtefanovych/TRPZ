package com.lab.text_editor.command;

import java.util.Optional;

/** Конкретна команда: вставка тексту в позицію курсора (замість виділеного фрагмента). */
public class InsertTextCommand extends TextEditCommand {

    private final String text;

    public InsertTextCommand(TextBuffer buffer, String name, String text) {
        super(buffer, name);
        this.text = text;
    }

    @Override
    public boolean canExecute() {
        return text != null && !text.isEmpty();
    }

    @Override
    protected Optional<Edit> prepare() {
        if (!canExecute()) {
            return Optional.empty();
        }
        return Optional.of(new Edit(buffer.getSelectionStart(), buffer.getSelectionEnd(), text));
    }

    @Override
    protected void afterExecute(int start, String insertedText) {
        int caret = start + insertedText.length();
        buffer.select(caret, caret);
    }
}
