package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для перевірки валідації та винятків у класі Book.
 */
class BookTest {

    @Test
    void shouldThrowExceptionWhenInvalidValueInSetter() {
        Book book = new Book("Кобзар", "Тарас Шевченко", 2020, 350.0, 720);

        assertThrows(IllegalArgumentException.class, () -> book.setPrice(-10.0));
        assertThrows(IllegalArgumentException.class, () -> book.setPages(0));
        assertThrows(IllegalArgumentException.class, () -> book.setYear(1200));
        assertThrows(IllegalArgumentException.class, () -> book.setTitle("  "));
    }

    @Test
    void shouldThrowExceptionWhenInvalidConstructorData() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Book("", "George Orwell", 1949, -50.0, -5);
        });
    }

    @Test
    void shouldCreateBookWhenDataIsValid() {
        Book book = new Book("1984", "George Orwell", 1949, 320.0, 328);

        assertEquals("1984", book.getTitle());
        assertEquals("George Orwell", book.getAuthor());
        assertEquals(1949, book.getYear());
        assertEquals(320.0, book.getPrice());
        assertEquals(328, book.getPages());
    }

    @Test
    void copyConstructorShouldCreateEqualIndependentObject() {
        Book original = new Book("Dune", "Frank Herbert", 1965, 400.0, 600, Genre.FANTASY);
        Book copy = new Book(original);

        assertNotSame(original, copy);
        assertEquals(original, copy);
        assertEquals(Genre.FANTASY, copy.getGenre());

        copy.setPrice(1.0);
        assertEquals(400.0, original.getPrice());
    }

    @Test
    void copyConstructorShouldRejectNull() {
        assertThrows(IllegalArgumentException.class, () -> new Book((Book) null));
    }

    @Test
    void staticCounterShouldCountCreatedObjects() {
        int before = Book.getCount();
        Book first = new Book("A", "B", 2000, 10.0, 10);
        assertEquals(before + 1, Book.getCount());

        new Book(first);
        assertEquals(before + 2, Book.getCount());

        new Book("A", "B", 2000, 10.0);
        assertEquals(before + 3, Book.getCount());
    }

    @Test
    void staticCounterShouldNotCountFailedCreation() {
        int before = Book.getCount();
        assertThrows(IllegalArgumentException.class, () -> new Book("", "B", 2000, 10.0, 10));
        assertEquals(before, Book.getCount());
    }

    @Test
    void genreShouldDefaultToOtherAndRejectNull() {
        Book book = new Book("A", "B", 2000, 10.0, 10);
        assertEquals(Genre.OTHER, book.getGenre());
        assertThrows(IllegalArgumentException.class, () -> book.setGenre(null));
        assertThrows(IllegalArgumentException.class,
                () -> new Book("A", "B", 2000, 10.0, 10, null));
    }
}
