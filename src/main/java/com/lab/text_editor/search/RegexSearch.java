package com.lab.text_editor.search;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/** Стратегія: пошук за регулярним виразом. */
public class RegexSearch implements SearchStrategy {

    @Override
    public String getName() {
        return "Регулярний вираз";
    }

    @Override
    public Optional<SearchMatch> find(String text, String query, int from) {
        if (query == null || query.isEmpty()) {
            return Optional.empty();
        }
        Pattern pattern;
        try {
            pattern = Pattern.compile(query, Pattern.MULTILINE | Pattern.UNICODE_CASE);
        } catch (PatternSyntaxException e) {
            throw new IllegalArgumentException("Некоректний регулярний вираз: " + e.getDescription(), e);
        }
        Matcher matcher = pattern.matcher(text);
        while (matcher.find(Math.min(Math.max(0, from), text.length()))) {
            if (matcher.end() > matcher.start()) {
                return Optional.of(new SearchMatch(matcher.start(), matcher.end()));
            }
            // порожній збіг пропускаємо, щоб не зациклитись
            from = matcher.end() + 1;
            if (from > text.length()) {
                break;
            }
        }
        return Optional.empty();
    }
}
