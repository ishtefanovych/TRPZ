package com.lab.text_editor.command;

import java.util.Optional;

/** Конкретна команда: дублювання рядка, у якому стоїть курсор. */
public class DuplicateLineCommand extends TextEditCommand {

    private int column;

    public DuplicateLineCommand(TextBuffer buffer) {
        super(buffer, "Дублювати рядок");
    }

    @Override
    protected Optional<Edit> prepare() {
        String text = buffer.getText();
        int caret = buffer.getSelectionStart();
        int lineStart = caret == 0 ? 0 : text.lastIndexOf('\n', caret - 1) + 1;
        int lineEnd = text.indexOf('\n', caret);
        if (lineEnd < 0) {
            lineEnd = text.length();
        }
        column = caret - lineStart;
        String line = text.substring(lineStart, lineEnd);
        return Optional.of(new Edit(lineEnd, lineEnd, "\n" + line));
    }

    @Override
    protected void afterExecute(int start, String insertedText) {
        // курсор на тій самій позиції, але вже в новому рядку
        int caret = start + 1 + column;
        buffer.select(caret, caret);
    }
}
