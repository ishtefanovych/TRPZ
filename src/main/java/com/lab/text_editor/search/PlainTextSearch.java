package com.lab.text_editor.search;

import java.util.Optional;

/** Стратегія: звичайний пошук підрядка з урахуванням регістру. */
public class PlainTextSearch implements SearchStrategy {

    @Override
    public String getName() {
        return "Звичайний (з урахуванням регістру)";
    }

    @Override
    public Optional<SearchMatch> find(String text, String query, int from) {
        if (query == null || query.isEmpty()) {
            return Optional.empty();
        }
        int index = text.indexOf(query, Math.max(0, from));
        return index < 0 ? Optional.empty() : Optional.of(new SearchMatch(index, index + query.length()));
    }
}
