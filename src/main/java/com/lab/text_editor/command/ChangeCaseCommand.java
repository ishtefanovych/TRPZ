package com.lab.text_editor.command;

import java.util.Optional;

/** Конкретна команда: перетворення виділеного тексту у верхній або нижній регістр. */
public class ChangeCaseCommand extends TextEditCommand {

    private final boolean upper;

    public ChangeCaseCommand(TextBuffer buffer, boolean upper) {
        super(buffer, upper ? "Верхній регістр" : "Нижній регістр");
        this.upper = upper;
    }

    @Override
    public boolean canExecute() {
        return buffer.getSelectionEnd() > buffer.getSelectionStart();
    }

    @Override
    protected Optional<Edit> prepare() {
        if (!canExecute()) {
            return Optional.empty();
        }
        String selected = buffer.getSelectedText();
        String changed = upper ? selected.toUpperCase() : selected.toLowerCase();
        return Optional.of(new Edit(buffer.getSelectionStart(), buffer.getSelectionEnd(), changed));
    }
}
