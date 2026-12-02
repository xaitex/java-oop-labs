package ua.edu.sumdu.j2se.pr4;

/**
 * Позиція бібліотечного фонду: книга та кількість її примірників у бібліотеці.
 * Клас-обгортка над {@link Book}, що додає до книги інформацію про кількість.
 * Змінювати кількість може лише {@link Library} (метод доступний у межах пакета).
 */
public class LibraryItem {

    private final Book book;
    private int quantity;

    /**
     * Створює позицію фонду.
     *
     * @param book книга (не null)
     * @param quantity кількість примірників (більше 0)
     * @throws IllegalArgumentException якщо книга null або кількість не додатна
     */
    LibraryItem(Book book, int quantity) {
        if (book == null) {
            throw new IllegalArgumentException("Книга не може бути null!");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Кількість примірників має бути більшою за 0!");
        }
        this.book = book;
        this.quantity = quantity;
    }

    /**
     * Повертає книгу.
     *
     * @return книга
     */
    public Book getBook() {
        return book;
    }

    /**
     * Повертає кількість примірників.
     *
     * @return кількість примірників
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Збільшує кількість примірників.
     *
     * @param amount на скільки збільшити (більше 0)
     */
    void addQuantity(int amount) {
        quantity += amount;
    }

    /**
     * Повертає дані книги разом із кількістю примірників.
     *
     * @return текстове подання позиції фонду
     */
    @Override
    public String toString() {
        return book + ", примірників: " + quantity;
    }
}
