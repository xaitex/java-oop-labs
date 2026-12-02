package ua.edu.sumdu.j2se.pr4;

import java.util.UUID;

/**
 * Власний виняток: книгу, над якою виконується операція, не знайдено у фонді бібліотеки.
 * Кидається методами {@link Library#update(Book, Book)}, {@link Library#updateQuantity(Book, int)}
 * і {@link Library#delete(Book)}, зокрема коли бібліотека порожня, а також
 * {@link Library#getByUuid(UUID)}, якщо книги з таким UUID немає.
 */
public class BookNotFoundException extends LibraryException {

    private final transient Book book;
    private final UUID uuid;

    /**
     * Створює виняток для книги, якої немає у фонді.
     *
     * @param book книга, яку шукали (не null)
     */
    public BookNotFoundException(Book book) {
        super("Книгу «" + book.getTitle() + "» (" + book.getAuthor() + ") не знайдено в бібліотеці.");
        this.book = book;
        this.uuid = book.getUuid();
    }

    /**
     * Створює виняток для UUID, якого немає у фонді.
     *
     * @param uuid шуканий UUID (не null)
     */
    public BookNotFoundException(UUID uuid) {
        super("Книгу з UUID " + uuid + " не знайдено в бібліотеці.");
        this.book = null;
        this.uuid = uuid;
    }

    /**
     * Повертає книгу, яку не знайдено.
     *
     * @return книга, передана в операцію, або {@code null}, якщо пошук виконувався за UUID
     */
    public Book getBook() {
        return book;
    }

    /**
     * Повертає UUID книги, яку не знайдено.
     *
     * @return UUID шуканої книги
     */
    public UUID getUuid() {
        return uuid;
    }
}
