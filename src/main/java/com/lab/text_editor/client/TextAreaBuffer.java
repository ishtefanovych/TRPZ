package com.lab.text_editor.client;

import com.lab.text_editor.command.TextBuffer;
import javafx.scene.control.TextArea;

public class TextAreaBuffer implements TextBuffer {

    private final TextArea area;

    public TextAreaBuffer(TextArea area) {
        this.area = area;
    }

    @Override
    public String getText() {
        return area.getText();
    }

    @Override
    public int getSelectionStart() {
        return area.getSelection().getStart();
    }

    @Override
    public int getSelectionEnd() {
        return area.getSelection().getEnd();
    }

    @Override
    public void replace(int start, int end, String text) {
        area.replaceText(start, end, text);
    }

    @Override
    public void select(int start, int end) {
        area.selectRange(start, end);
    }
}
