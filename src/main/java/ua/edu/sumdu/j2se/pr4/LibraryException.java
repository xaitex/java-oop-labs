package ua.edu.sumdu.j2se.pr4;

/**
 * Базовий власний виняток для логічно некоректних операцій над фондом бібліотеки
 * (книги немає, книга дублює іншу позицію). Від нього успадковані {@link BookNotFoundException}
 * і {@link DuplicateBookException}, тому драйвер може перехопити обидва одним блоком {@code catch}.
 *
 * <p>Виняток неперевірюваний ({@link RuntimeException}): це помилка операції, а не збій вводу-виводу,
 * і методи {@link Library} можна викликати без обов'язкового {@code try}, як і раніше.</p>
 */
public class LibraryException extends RuntimeException {

    /**
     * Створює виняток з повідомленням.
     *
     * @param message зрозуміле користувачу повідомлення
     */
    public LibraryException(String message) {
        super(message);
    }
}
