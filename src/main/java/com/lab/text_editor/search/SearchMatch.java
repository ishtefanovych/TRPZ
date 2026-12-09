package com.lab.text_editor.search;

/** Діапазон знайденого фрагмента: [start, end). */
public record SearchMatch(int start, int end) {
    public int length() {
        return end - start;
    }
}
