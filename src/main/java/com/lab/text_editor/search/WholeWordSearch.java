package com.lab.text_editor.search;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Стратегія: пошук цілого слова (без урахування регістру), а не частини іншого слова. */
public class WholeWordSearch implements SearchStrategy {

    @Override
    public String getName() {
        return "Тільки слово повністю";
    }

    @Override
    public Optional<SearchMatch> find(String text, String query, int from) {
        if (query == null || query.isEmpty()) {
            return Optional.empty();
        }
        Pattern pattern = Pattern.compile("(?<![\\p{L}\\p{N}_])" + Pattern.quote(query) + "(?![\\p{L}\\p{N}_])",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        Matcher matcher = pattern.matcher(text);
        return matcher.find(Math.min(Math.max(0, from), text.length()))
                ? Optional.of(new SearchMatch(matcher.start(), matcher.end()))
                : Optional.empty();
    }
}
