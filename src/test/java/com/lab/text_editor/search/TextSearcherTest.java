package com.lab.text_editor.search;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextSearcherTest {
    private static final String TEXT = "Привіт світе. привіт! Приватний привіт_1 привіт";

    private final TextSearcher searcher = new TextSearcher(new PlainTextSearch());

    @Test
    void plainSearchIsCaseSensitive() {
        assertEquals(1, searcher.findAll(TEXT, "Привіт").size());
    }

    @Test
    void strategyCanBeReplacedAtRuntime() {
        searcher.setStrategy(new CaseInsensitiveSearch());
        assertEquals(4, searcher.findAll(TEXT, "привіт").size());
        searcher.setStrategy(new WholeWordSearch());
        assertEquals(3, searcher.findAll(TEXT, "привіт").size());
    }

    @Test
    void regexSearch() {
        searcher.setStrategy(new RegexSearch());
        assertEquals(5, searcher.findAll(TEXT, "[Пп]ри\\p{L}+").size());
        assertThrows(IllegalArgumentException.class, () -> searcher.findNext(TEXT, "(", 0));
    }

    @Test
    void findNextWrapsAroundToStart() {
        assertTrue(searcher.findNext(TEXT, "світ", 100).isPresent());
        assertTrue(searcher.findNext(TEXT, "немає", 0).isEmpty());
    }
}
