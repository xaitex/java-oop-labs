package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для методів пошуку класу Library.
 * Кожен тест також перевіряє, що пошук не змінює фонд бібліотеки.
 */
class LibrarySearchTest {

    private Library library;
    private List<LibraryItem> snapshot;
    private int copiesBefore;

    @BeforeEach
    void setUp() {
        library = new Library("Бібліотека", "Суми");
        int quantity = 1;
        for (Book book : BookFactoryTest.allTypes()) {
            library.addNewBook(book, quantity++);
        }
        library.addNewBook(new PaperBook("Кобзар. Ілюстроване видання", "Тарас Шевченко", 2014, 900.0, 640,
                Genre.FICTION, CoverType.HARDCOVER, 1800), 2);
        snapshot = new ArrayList<>(library.getItems());
        copiesBefore = library.getTotalCopies();
    }

    private void assertLibraryUnchanged() {
        assertEquals(snapshot.size(), library.size());
        for (int i = 0; i < snapshot.size(); i++) {
            assertSame(snapshot.get(i), library.getItems().get(i));
        }
        assertEquals(copiesBefore, library.getTotalCopies());
    }

    private Book bookAt(int index) {
        return library.getItems().get(index).getBook();
    }

    @Test
    void searchByTitleShouldIgnoreCaseAndFindPartialMatches() {
        List<LibraryItem> found = library.searchByTitle("  кОБЗАР ");
        assertEquals(2, found.size());
        assertSame(bookAt(0), found.get(0).getBook());
        assertEquals(1, found.get(0).getQuantity());
        assertSame(bookAt(5), found.get(1).getBook());
        assertTrue(library.searchByTitle("Гаррі").isEmpty());
        assertLibraryUnchanged();
    }

    @Test
    void searchByAuthorShouldFindAllBooksOfAuthor() {
        assertEquals(2, library.searchByAuthor("шевченко").size());
        assertEquals(1, library.searchByAuthor("Martin").size());
        assertTrue(library.searchByAuthor("Франко").isEmpty());
        assertLibraryUnchanged();
    }

    @Test
    void searchByYearRangeShouldIncludeBounds() {
        assertEquals(2, library.searchByYearRange(2019, 2019).size());
        assertEquals(4, library.searchByYearRange(2019, 2021).size());
        assertEquals(6, library.searchByYearRange(1450, 2026).size());
        assertTrue(library.searchByYearRange(1900, 2000).isEmpty());
        assertLibraryUnchanged();
    }

    @Test
    void searchByPriceRangeShouldIncludeBounds() {
        List<LibraryItem> found = library.searchByPriceRange(280.5, 399.0);
        assertEquals(3, found.size());
        assertSame(bookAt(0), found.get(0).getBook());
        assertSame(bookAt(2), found.get(1).getBook());
        assertSame(bookAt(3), found.get(2).getBook());
        assertTrue(library.searchByPriceRange(1000, 5000).isEmpty());
        assertLibraryUnchanged();
    }

    @Test
    void searchByGenreShouldReturnOnlyThatGenre() {
        List<LibraryItem> found = library.searchByGenre(Genre.FICTION);
        assertEquals(3, found.size());
        for (LibraryItem item : found) {
            assertEquals(Genre.FICTION, item.getBook().getGenre());
        }
        assertTrue(library.searchByGenre(Genre.HISTORY).isEmpty());
        assertLibraryUnchanged();
    }

    @Test
    void searchByTypeShouldTakeInheritanceIntoAccount() {
        assertEquals(6, library.searchByType(Book.class).size());
        assertEquals(1, library.searchByType(EBook.class).size());
        List<LibraryItem> paper = library.searchByType(PaperBook.class);
        assertEquals(4, paper.size());
        assertInstanceOf(Textbook.class, paper.get(2).getBook());
        assertEquals(5, paper.get(2).getQuantity());
        assertEquals(1, library.searchByType(AudioBook.class).size());
        assertLibraryUnchanged();
    }

    @Test
    void searchInEmptyLibraryShouldReturnEmptyList() {
        Library empty = new Library("Порожня", "Суми");
        assertTrue(empty.searchByTitle("a").isEmpty());
        assertTrue(empty.searchByAuthor("a").isEmpty());
        assertTrue(empty.searchByYearRange(1450, 2026).isEmpty());
        assertTrue(empty.searchByPriceRange(0, 1000).isEmpty());
        assertTrue(empty.searchByGenre(Genre.OTHER).isEmpty());
        assertTrue(empty.searchByType(Book.class).isEmpty());
    }

    @Test
    void resultListShouldBeIndependentFromLibrary() {
        List<LibraryItem> found = library.searchByType(Book.class);
        found.clear();
        assertLibraryUnchanged();
    }
}
