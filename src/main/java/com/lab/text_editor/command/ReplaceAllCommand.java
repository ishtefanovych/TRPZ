package com.lab.text_editor.command;

import com.lab.text_editor.search.SearchMatch;
import com.lab.text_editor.search.TextSearcher;

import java.util.List;
import java.util.Optional;

/**
 * Конкретна команда: замінити всі входження запиту.
 * Пошук виконується поточною стратегією {@link TextSearcher} (шаблон «Strategy» з ЛР4),
 * тому заміна працює в усіх режимах: звичайний, без регістру, ціле слово, регулярний вираз.
 */
public class ReplaceAllCommand extends TextEditCommand {

    private final TextSearcher searcher;
    private final String query;
    private final String replacement;
    private int replacedCount;

    public ReplaceAllCommand(TextBuffer buffer, TextSearcher searcher, String query, String replacement) {
        super(buffer, "Замінити всі «" + query + "»");
        this.searcher = searcher;
        this.query = query;
        this.replacement = replacement == null ? "" : replacement;
    }

    @Override
    public boolean canExecute() {
        return query != null && !query.isEmpty();
    }

    @Override
    protected Optional<Edit> prepare() {
        if (!canExecute()) {
            return Optional.empty();
        }
        String text = buffer.getText();
        List<SearchMatch> matches = searcher.findAll(text, query);
        replacedCount = matches.size();
        if (matches.isEmpty()) {
            return Optional.empty();
        }
        // змінюємо лише фрагмент від першого до останнього збігу
        int from = matches.get(0).start();
        int to = matches.get(matches.size() - 1).end();
        StringBuilder sb = new StringBuilder();
        int pos = from;
        for (SearchMatch m : matches) {
            sb.append(text, pos, m.start()).append(replacement);
            pos = m.end();
        }
        sb.append(text, pos, to);
        return Optional.of(new Edit(from, to, sb.toString()));
    }

    @Override
    protected void afterExecute(int start, String insertedText) {
        buffer.select(start, start);
    }

    /** Кількість замінених входжень (після першого виконання). */
    public int getReplacedCount() {
        return replacedCount;
    }
}
