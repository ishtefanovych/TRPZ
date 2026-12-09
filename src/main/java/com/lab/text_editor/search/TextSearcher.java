package com.lab.text_editor.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Контекст шаблону «Strategy»: зберігає поточну стратегію пошуку і делегує їй роботу.
 * Стратегію можна замінити під час виконання через {@link #setStrategy(SearchStrategy)}.
 */
public class TextSearcher {
    private SearchStrategy strategy;

    public TextSearcher(SearchStrategy strategy) {
        setStrategy(strategy);
    }

    public SearchStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(SearchStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    /** Наступне входження, починаючи з позиції {@code from}; якщо далі немає - пошук з початку тексту. */
    public Optional<SearchMatch> findNext(String text, String query, int from) {
        Optional<SearchMatch> match = strategy.find(text, query, from);
        if (match.isEmpty() && from > 0) {
            match = strategy.find(text, query, 0);
        }
        return match;
    }

    /** Усі входження (без перекриття). */
    public List<SearchMatch> findAll(String text, String query) {
        List<SearchMatch> result = new ArrayList<>();
        int pos = 0;
        while (pos <= text.length()) {
            Optional<SearchMatch> match = strategy.find(text, query, pos);
            if (match.isEmpty()) {
                break;
            }
            result.add(match.get());
            pos = Math.max(match.get().end(), pos + 1);
        }
        return result;
    }
}
