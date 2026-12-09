package com.lab.text_editor.command;

import com.lab.text_editor.search.CaseInsensitiveSearch;
import com.lab.text_editor.search.TextSearcher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandHistoryTest {

    /** Простий одержувач команд для тестів (без JavaFX). */
    static class StringBuffer implements TextBuffer {
        private String text;
        private int selStart;
        private int selEnd;

        StringBuffer(String text) {
            this.text = text;
        }

        @Override
        public String getText() {
            return text;
        }

        @Override
        public int getSelectionStart() {
            return selStart;
        }

        @Override
        public int getSelectionEnd() {
            return selEnd;
        }

        @Override
        public void replace(int start, int end, String t) {
            text = text.substring(0, start) + t + text.substring(end);
        }

        @Override
        public void select(int start, int end) {
            selStart = start;
            selEnd = end;
        }
    }

    private final StringBuffer buffer = new StringBuffer("привіт світе\nдругий рядок");
    private final CommandHistory history = new CommandHistory();

    @Test
    void changeCaseUndoRedo() {
        buffer.select(0, 6);
        assertTrue(history.execute(new ChangeCaseCommand(buffer, true)));
        assertEquals("ПРИВІТ світе\nдругий рядок", buffer.getText());

        assertTrue(history.undo());
        assertEquals("привіт світе\nдругий рядок", buffer.getText());
        assertTrue(history.redo());
        assertEquals("ПРИВІТ світе\nдругий рядок", buffer.getText());
    }

    @Test
    void changeCaseIsDisabledWithoutSelection() {
        buffer.select(3, 3);
        assertFalse(new ChangeCaseCommand(buffer, true).canExecute());
        assertFalse(history.execute(new ChangeCaseCommand(buffer, true)));
        assertFalse(history.canUndo());
    }

    @Test
    void duplicateLine() {
        buffer.select(15, 15); // курсор у другому рядку
        history.execute(new DuplicateLineCommand(buffer));
        assertEquals("привіт світе\nдругий рядок\nдругий рядок", buffer.getText());
        history.undo();
        assertEquals("привіт світе\nдругий рядок", buffer.getText());
    }

    @Test
    void insertTextReplacesSelection() {
        buffer.select(7, 12);
        history.execute(new InsertTextCommand(buffer, "Вставка", "всім"));
        assertEquals("привіт всім\nдругий рядок", buffer.getText());
        assertEquals(11, buffer.getSelectionStart());
    }

    @Test
    void replaceAllUsesSearchStrategy() {
        StringBuffer b = new StringBuffer("Кіт, кіт і КІТ");
        TextSearcher searcher = new TextSearcher(new CaseInsensitiveSearch());
        ReplaceAllCommand cmd = new ReplaceAllCommand(b, searcher, "кіт", "пес");
        assertTrue(history.execute(cmd));
        assertEquals("пес, пес і пес", b.getText());
        assertEquals(3, cmd.getReplacedCount());
        history.undo();
        assertEquals("Кіт, кіт і КІТ", b.getText());
    }

    @Test
    void newCommandClearsRedoAndLogIsKept() {
        buffer.select(0, 6);
        history.execute(new ChangeCaseCommand(buffer, true));
        history.undo();
        assertTrue(history.canRedo());
        buffer.select(0, 0);
        history.execute(new InsertTextCommand(buffer, "Вставка", ">"));
        assertFalse(history.canRedo());
        assertEquals(3, history.getLog().size());
    }

    @Test
    void historyLimit() {
        CommandHistory small = new CommandHistory(2);
        for (int i = 0; i < 3; i++) {
            buffer.select(0, 0);
            small.execute(new InsertTextCommand(buffer, "Вставка", "x"));
        }
        assertTrue(small.undo());
        assertTrue(small.undo());
        assertFalse(small.undo());
        assertEquals("xпривіт світе\nдругий рядок", buffer.getText());
    }
}
