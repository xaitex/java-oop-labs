package ua.edu.sumdu.j2se.pr4;

import java.util.List;
import java.util.UUID;

/**
 * Спільний контракт для об'єктів, що мають стабільний унікальний ідентифікатор {@link UUID}.
 * Інтерфейс реалізують книги ({@link Book} і всі похідні класи) та позиції фонду
 * ({@link LibraryItem}), тому пошук за UUID працює однаково для будь-якої такої колекції.
 */
public interface Identifiable {

    /**
     * Повертає унікальний ідентифікатор об'єкта.
     *
     * @return UUID об'єкта (не null)
     */
    UUID getUuid();

    /**
     * Шукає в списку об'єкт із заданим UUID. Список не змінюється.
     *
     * @param items список об'єктів, що реалізують {@link Identifiable}
     * @param uuid  шуканий ідентифікатор
     * @param <T>   тип об'єктів списку
     * @return знайдений об'єкт або {@code null}, якщо об'єкта з таким UUID немає
     * @throws IllegalArgumentException якщо список або UUID дорівнює null
     */
    static <T extends Identifiable> T findByUuid(List<T> items, UUID uuid) {
        if (items == null || uuid == null) {
            throw new IllegalArgumentException("Список і UUID для пошуку не можуть бути null");
        }
        for (T item : items) {
            if (uuid.equals(item.getUuid())) {
                return item;
            }
        }
        return null;
    }
}
