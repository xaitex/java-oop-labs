package ua.edu.sumdu.j2se.pr4;

import java.util.List;

/**
 * Результат зчитування файлу: відновлена бібліотека та повідомлення про пропущені некоректні записи.
 *
 * @param library бібліотека з книгами, які вдалося прочитати
 * @param errors описи помилок (номер рядка або об'єкта та причина)
 */
public record LoadResult(Library library, List<String> errors) {

    /**
     * Чи були у файлі некоректні записи.
     *
     * @return {@code true}, якщо хоча б один запис пропущено
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
