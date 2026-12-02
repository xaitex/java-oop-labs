package ua.edu.sumdu.j2se.pr4;

import java.util.UUID;

/**
 * Позиція бібліотечного фонду: книга та кількість її примірників у бібліотеці.
 * Клас-обгортка над {@link Book}, що додає до книги інформацію про кількість.
 * Змінювати книгу та кількість може лише {@link Library} (методи доступні в межах пакета).
 * Позиція реалізує {@link Identifiable}: її ідентифікатор - UUID книги.
 */
public class LibraryItem implements Identifiable {

    private Book book;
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
            throw new InvalidFieldValueException("quantity", quantity, "Кількість примірників має бути більшою за 0!");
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
     * Повертає UUID позиції фонду - це UUID книги, яку вона містить.
     *
     * @return UUID книги
     */
    @Override
    public UUID getUuid() {
        return book.getUuid();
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
     * Замінює книгу позиції новою (модифікація, див. {@link Library#update(Book, Book)}).
     *
     * @param book нова книга (не null)
     */
    void setBook(Book book) {
        this.book = book;
    }

    /**
     * Встановлює нову кількість примірників (див. {@link Library#updateQuantity(Book, int)}).
     *
     * @param quantity нова кількість (більше 0)
     */
    void setQuantity(int quantity) {
        this.quantity = quantity;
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
