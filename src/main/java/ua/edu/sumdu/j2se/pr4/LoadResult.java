package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.List;

/**
 * Результат зчитування файлу: створені об'єкти та повідомлення про пропущені некоректні записи.
 *
 * @param books успішно створені об'єкти
 * @param errors описи помилок (номер рядка або об'єкта та причина)
 */
public record LoadResult(ArrayList<Book> books, List<String> errors) {

    /**
     * Чи були у файлі некоректні записи.
     *
     * @return {@code true}, якщо хоча б один запис пропущено
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
