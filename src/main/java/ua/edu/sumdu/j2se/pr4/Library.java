package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.List;

/**
 * Клас "Бібліотека" демонструє агрегацію: бібліотека містить колекцію об'єктів {@link Book},
 * але книги існують незалежно від неї (їх створюють поза бібліотекою і можуть передати іншій).
 */
public class Library {
    private String name;
    private final List<Book> books;

    /**
     * Створює порожню бібліотеку.
     *
     * @param name назва бібліотеки (не порожня)
     * @throws IllegalArgumentException якщо назва порожня або null
     */
    public Library(String name) {
        setName(name);
        this.books = new ArrayList<>();
    }

    /**
     * Повертає назву бібліотеки.
     *
     * @return назва бібліотеки
     */
    public String getName() { return name; }

    /**
     * Встановлює назву бібліотеки.
     *
     * @param name нова назва (не null і не порожня)
     * @throws IllegalArgumentException якщо назва порожня або null
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва бібліотеки не може бути порожньою!");
        }
        this.name = name.trim();
    }

    /**
     * Додає книгу до бібліотеки (зберігається посилання на передану книгу).
     *
     * @param book книга для додавання (не null)
     * @throws IllegalArgumentException якщо книга дорівнює null
     */
    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Не можна додати null до бібліотеки!");
        }
        books.add(book);
    }

    /**
     * Видаляє книгу з бібліотеки за номером (нумерація з 1). Сам об'єкт книги не знищується.
     *
     * @param number номер книги від 1 до кількості книг
     * @return видалена книга
     * @throws IllegalArgumentException якщо номер поза допустимим діапазоном
     */
    public Book removeBook(int number) {
        checkNumber(number);
        return books.remove(number - 1);
    }

    /**
     * Повертає книгу за номером (нумерація з 1).
     *
     * @param number номер книги від 1 до кількості книг
     * @return книга з указаним номером
     * @throws IllegalArgumentException якщо номер поза допустимим діапазоном
     */
    public Book getBook(int number) {
        checkNumber(number);
        return books.get(number - 1);
    }

    /**
     * Повертає кількість книг у бібліотеці.
     *
     * @return кількість книг
     */
    public int size() { return books.size(); }

    /**
     * Повертає копію списку книг (зміна повернутого списку не впливає на бібліотеку).
     *
     * @return новий список із книгами бібліотеки
     */
    public List<Book> getBooks() {
        return new ArrayList<>(books);
    }

    /**
     * Повертає книги заданого жанру.
     *
     * @param genre жанр для пошуку (не null)
     * @return список книг цього жанру (може бути порожнім)
     * @throws IllegalArgumentException якщо жанр дорівнює null
     */
    public List<Book> findByGenre(Genre genre) {
        if (genre == null) {
            throw new IllegalArgumentException("Жанр для пошуку не може бути null!");
        }
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (book.getGenre() == genre) {
                result.add(book);
            }
        }
        return result;
    }

    /**
     * Обчислює сумарну вартість усіх книг у бібліотеці.
     *
     * @return сума цін усіх книг у гривнях
     */
    public double getTotalPrice() {
        double sum = 0;
        for (Book book : books) {
            sum += book.getPrice();
        }
        return sum;
    }

    /**
     * Перевіряє коректність номера книги.
     *
     * @param number номер для перевірки (нумерація з 1)
     * @throws IllegalArgumentException якщо номер поза діапазоном
     */
    private void checkNumber(int number) {
        if (number < 1 || number > books.size()) {
            throw new IllegalArgumentException(
                    "Номер книги має бути від 1 до " + books.size() + "!");
        }
    }

    @Override
    public String toString() {
        return "Library{name='" + name + "', books=" + books.size() + "}";
    }
}
