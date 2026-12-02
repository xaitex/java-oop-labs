package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для класу Library (агрегація книг).
 */
class LibraryTest {

    private Library createLibrary() {
        Library library = new Library("Тестова");
        library.addBook(new Book("A", "X", 2000, 100.0, 10, Genre.FICTION));
        library.addBook(new Book("B", "Y", 2001, 200.5, 20, Genre.SCIENCE));
        library.addBook(new Book("C", "Z", 2002, 50.0, 30, Genre.FICTION));
        return library;
    }

    @Test
    void shouldRejectInvalidNameAndNullBook() {
        assertThrows(IllegalArgumentException.class, () -> new Library(" "));
        assertThrows(IllegalArgumentException.class, () -> new Library(null));
        Library library = new Library("L");
        assertThrows(IllegalArgumentException.class, () -> library.addBook(null));
    }

    @Test
    void shouldAggregateBooksByReference() {
        Library library = new Library("L");
        Book book = new Book("A", "X", 2000, 100.0, 10);
        library.addBook(book);

        assertSame(book, library.getBook(1));
        assertEquals(1, library.size());
    }

    @Test
    void getBooksShouldReturnCopyOfList() {
        Library library = createLibrary();
        library.getBooks().clear();
        assertEquals(3, library.size());
    }

    @Test
    void shouldFindBooksByGenre() {
        Library library = createLibrary();
        assertEquals(2, library.findByGenre(Genre.FICTION).size());
        assertEquals(0, library.findByGenre(Genre.HISTORY).size());
        assertThrows(IllegalArgumentException.class, () -> library.findByGenre(null));
    }

    @Test
    void shouldCalculateTotalPrice() {
        assertEquals(350.5, createLibrary().getTotalPrice(), 0.0001);
    }

    @Test
    void shouldValidateBookNumberOnRemoveAndGet() {
        Library library = createLibrary();
        assertThrows(IllegalArgumentException.class, () -> library.getBook(0));
        assertThrows(IllegalArgumentException.class, () -> library.removeBook(4));

        Book removed = library.removeBook(1);
        assertEquals("A", removed.getTitle());
        assertEquals(2, library.size());
    }
}
