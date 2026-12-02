package ua.edu.sumdu.j2se.pr4;

/**
 * Власний виняток: книгу, над якою виконується операція, не знайдено у фонді бібліотеки.
 * Кидається методами {@link Library#update(Book, Book)}, {@link Library#updateQuantity(Book, int)}
 * і {@link Library#delete(Book)}, зокрема коли бібліотека порожня.
 */
public class BookNotFoundException extends LibraryException {

    private final transient Book book;

    /**
     * Створює виняток для книги, якої немає у фонді.
     *
     * @param book книга, яку шукали (не null)
     */
    public BookNotFoundException(Book book) {
        super("Книгу «" + book.getTitle() + "» (" + book.getAuthor() + ") не знайдено в бібліотеці.");
        this.book = book;
    }

    /**
     * Повертає книгу, яку не знайдено.
     *
     * @return книга, передана в операцію
     */
    public Book getBook() {
        return book;
    }
}
