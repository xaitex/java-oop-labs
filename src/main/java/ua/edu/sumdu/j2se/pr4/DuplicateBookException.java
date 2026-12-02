package ua.edu.sumdu.j2se.pr4;

import java.util.UUID;

/**
 * Власний виняток: операція створила б у фонді дублікат - другу позицію з такими самими даними книги
 * ({@link Library#update(Book, Book)}) або іншу книгу з UUID, який уже використовується
 * ({@link Library#addNewBook(Book, int)}).
 */
public class DuplicateBookException extends LibraryException {

    private final UUID existingUuid;

    /**
     * Створює виняток.
     *
     * @param existingUuid UUID позиції фонду, яку дублювала б операція
     * @param message зрозуміле користувачу повідомлення
     */
    public DuplicateBookException(UUID existingUuid, String message) {
        super(message);
        this.existingUuid = existingUuid;
    }

    /**
     * Повертає UUID позиції фонду, яка вже містить такі дані або такий ідентифікатор.
     *
     * @return UUID наявної позиції
     */
    public UUID getExistingUuid() {
        return existingUuid;
    }
}
