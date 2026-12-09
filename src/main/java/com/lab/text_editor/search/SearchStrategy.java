package com.lab.text_editor.search;

import java.util.Optional;

/**
 * Шаблон «Strategy»: спільний інтерфейс алгоритмів пошуку в тексті.
 * Кожна реалізація інкапсулює свій спосіб порівняння.
 */
public interface SearchStrategy {

    /** Назва режиму пошуку для відображення в інтерфейсі. */
    String getName();

    /**
     * Шукає перше входження запиту в тексті, починаючи з позиції {@code from}.
     *
     * @return знайдений діапазон або порожнє значення, якщо збігів немає
     * @throws IllegalArgumentException якщо запит некоректний для цієї стратегії
     */
    Optional<SearchMatch> find(String text, String query, int from);
}
