package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для перевірки валідації та винятків у абстрактному класі Book.
 * Спільна логіка базового класу перевіряється через тестовий підклас {@link SimpleBook}.
 */
class BookTest {

    @Test
    void shouldThrowExceptionWhenInvalidValueInSetter() {
        Book book = new SimpleBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720);

        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setPrice(-10.0);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setPages(0);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setYear(1200);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setTitle("  ");
            }
        });
    }

    @Test
    void shouldThrowExceptionWhenInvalidConstructorData() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new SimpleBook("", "George Orwell", 1949, -50.0, -5);
            }
        });
    }

    @Test
    void shouldCreateBookWhenDataIsValid() {
        Book book = new SimpleBook("1984", "George Orwell", 1949, 320.0, 328);

        assertEquals("1984", book.getTitle());
        assertEquals("George Orwell", book.getAuthor());
        assertEquals(1949, book.getYear());
        assertEquals(320.0, book.getPrice());
        assertEquals(328, book.getPages());
    }

    @Test
    void genreShouldDefaultToOtherAndRejectNull() {
        Book book = new SimpleBook("A", "B", 2000, 10.0, 10);
        assertEquals(Genre.OTHER, book.getGenre());
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setGenre(null);
            }
        });
        assertThrows(IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() throws Throwable {
                        new SimpleBook("A", "B", 2000, 10.0, 10, null);
                    }
                });
    }
}
