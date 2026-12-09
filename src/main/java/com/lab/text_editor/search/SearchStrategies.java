package com.lab.text_editor.search;

import java.util.List;

/** Перелік доступних стратегій пошуку (для випадного списку в інтерфейсі). */
public final class SearchStrategies {
    private SearchStrategies() {
    }

    public static List<SearchStrategy> all() {
        return List.of(new PlainTextSearch(), new CaseInsensitiveSearch(),
                new WholeWordSearch(), new RegexSearch());
    }
}
