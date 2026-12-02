package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для методів пошуку в драйвері BookDriver.
 * Кожен тест також перевіряє, що пошук не змінює колекцію.
 */
class SearchTest {

    private List<Book> books;
    private List<Book> snapshot;

    @BeforeEach
    void setUp() {
        books = new ArrayList<>(BookFactoryTest.allTypes());
        books.add(new PaperBook("Кобзар. Ілюстроване видання", "Тарас Шевченко", 2014, 900.0, 640,
                Genre.FICTION, CoverType.HARDCOVER, 1800));
        snapshot = new ArrayList<>(books);
    }

    private void assertCollectionUnchanged() {
        assertEquals(snapshot.size(), books.size());
        for (int i = 0; i < snapshot.size(); i++) {
            assertSame(snapshot.get(i), books.get(i));
        }
    }

    @Test
    void searchByTitleShouldIgnoreCaseAndFindPartialMatches() {
        List<Book> found = BookDriver.searchByTitle(books, "  кОБЗАР ");
        assertEquals(2, found.size());
        assertSame(books.get(0), found.get(0));
        assertSame(books.get(5), found.get(1));
        assertTrue(BookDriver.searchByTitle(books, "Гаррі").isEmpty());
        assertCollectionUnchanged();
    }

    @Test
    void searchByAuthorShouldFindAllBooksOfAuthor() {
        List<Book> found = BookDriver.searchByAuthor(books, "шевченко");
        assertEquals(2, found.size());
        assertEquals(1, BookDriver.searchByAuthor(books, "Martin").size());
        assertTrue(BookDriver.searchByAuthor(books, "Франко").isEmpty());
        assertCollectionUnchanged();
    }

    @Test
    void searchByYearRangeShouldIncludeBounds() {
        assertEquals(2, BookDriver.searchByYearRange(books, 2019, 2019).size());
        assertEquals(4, BookDriver.searchByYearRange(books, 2019, 2021).size());
        assertEquals(6, BookDriver.searchByYearRange(books, 1450, 2026).size());
        assertTrue(BookDriver.searchByYearRange(books, 1900, 2000).isEmpty());
        assertCollectionUnchanged();
    }

    @Test
    void searchInEmptyCollectionShouldReturnEmptyList() {
        List<Book> empty = new ArrayList<>();
        assertTrue(BookDriver.searchByTitle(empty, "a").isEmpty());
        assertTrue(BookDriver.searchByAuthor(empty, "a").isEmpty());
        assertTrue(BookDriver.searchByYearRange(empty, 1450, 2026).isEmpty());
    }
}
