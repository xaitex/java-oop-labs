package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для отримання відсортованого списку книг бібліотеки (пункт меню 4): природний порядок
 * (Comparable) і критерії-компаратори {@link BookComparators} (Comparator).
 */
class LibrarySortTest {

    @Test
    void emptyLibraryShouldGiveEmptySortedList() {
        Library library = new Library("Порожня", "Суми");
        assertTrue(library.getSortedBooks().isEmpty());
    }

    @Test
    void singleBookShouldBeReturnedAsIs() {
        Library library = new Library("Бібліотека", "Суми");
        Book book = BookFactoryTest.allTypes().get(0);
        library.addNewBook(book, 3);
        List<Book> sorted = library.getSortedBooks();
        assertEquals(1, sorted.size());
        assertSame(book, sorted.get(0));
    }

    @Test
    void severalBooksShouldBeSortedByTitle() {
        Library library = TextFileStorageTest.sampleLibrary();
        List<Book> sorted = library.getSortedBooks();
        assertEquals(5, sorted.size());
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue(sorted.get(i - 1).compareTo(sorted.get(i)) <= 0);
        }
        assertEquals("Clean Code", sorted.get(0).getTitle());
        assertEquals("Алгебра", sorted.get(1).getTitle());
        assertInstanceOf(Textbook.class, sorted.get(1));
        assertEquals("Тигролови", sorted.get(4).getTitle());
    }

    @Test
    void sortingShouldNotChangeLibrary() {
        Library library = TextFileStorageTest.sampleLibrary();
        List<LibraryItem> before = new ArrayList<>(library.getItems());
        List<Book> sorted = library.getSortedBooks();
        sorted.clear();
        assertEquals(before.size(), library.size());
        for (int i = 0; i < before.size(); i++) {
            assertSame(before.get(i), library.getItems().get(i));
        }
        assertEquals(15, library.getTotalCopies());
        assertEquals(5, library.getSortedBooks().size());
    }

    @Test
    void booksWithEqualSortKeyShouldKeepInsertionOrder() {
        Library library = new Library("Бібліотека", "Суми");
        Book expensive = new PaperBook("Кобзар", "Тарас Шевченко", 2020, 900.0, 720, Genre.FICTION,
                CoverType.HARDCOVER, 1800);
        Book cheap = new PaperBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION,
                CoverType.PAPERBACK, 600);
        Book first = new EBook("Абетка", "Автор", 2020, 10.0, 10, Genre.OTHER, FileFormat.PDF, 1.0);
        library.addNewBook(expensive, 1);
        library.addNewBook(cheap, 1);
        library.addNewBook(first, 1);
        assertEquals(0, expensive.compareTo(cheap));
        List<Book> sorted = library.getSortedBooks();
        assertSame(first, sorted.get(0));
        assertSame(expensive, sorted.get(1));
        assertSame(cheap, sorted.get(2));
    }

    @Test
    void emptyLibraryShouldGiveEmptyListForEveryComparator() {
        Library library = new Library("Порожня", "Суми");
        for (Comparator<Book> comparator : criteria()) {
            assertTrue(library.getSortedBooks(comparator).isEmpty());
        }
    }

    @Test
    void singleBookShouldBeReturnedForEveryComparator() {
        Library library = new Library("Бібліотека", "Суми");
        Book book = BookFactoryTest.allTypes().get(1);
        library.addNewBook(book, 2);
        for (Comparator<Book> comparator : criteria()) {
            List<Book> sorted = library.getSortedBooks(comparator);
            assertEquals(1, sorted.size());
            assertSame(book, sorted.get(0));
        }
    }

    @Test
    void severalBooksShouldBeSortedByChosenComparator() {
        Library library = TextFileStorageTest.sampleLibrary();
        for (Comparator<Book> comparator : criteria()) {
            List<Book> sorted = library.getSortedBooks(comparator);
            assertEquals(5, sorted.size());
            for (int i = 1; i < sorted.size(); i++) {
                assertTrue(comparator.compare(sorted.get(i - 1), sorted.get(i)) <= 0);
            }
        }
        assertEquals("Алгебра", library.getSortedBooks(BookComparators.BY_PRICE_ASC).get(0).getTitle());
        assertEquals("Clean Code", library.getSortedBooks(BookComparators.BY_PRICE_ASC).get(4).getTitle());
        assertEquals("Алгебра", library.getSortedBooks(BookComparators.BY_YEAR_DESC).get(0).getTitle());
        assertInstanceOf(AudioBook.class, library.getSortedBooks(BookComparators.BY_TYPE).get(0));
    }

    @Test
    void comparatorSortingShouldNotChangeLibraryAndShouldBeStable() {
        Library library = new Library("Бібліотека", "Суми");
        Book first = new PaperBook("Кобзар", "Тарас Шевченко", 2020, 900.0, 720, Genre.FICTION,
                CoverType.HARDCOVER, 1800);
        Book second = new PaperBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION,
                CoverType.PAPERBACK, 600);
        library.addNewBook(first, 1);
        library.addNewBook(second, 4);
        assertEquals(0, BookComparators.BY_AUTHOR.compare(first, second));
        List<Book> byAuthor = library.getSortedBooks(BookComparators.BY_AUTHOR);
        assertSame(first, byAuthor.get(0));
        assertSame(second, byAuthor.get(1));
        List<Book> byPrice = library.getSortedBooks(BookComparators.BY_PRICE_ASC);
        assertSame(second, byPrice.get(0));
        assertSame(first, library.getItems().get(0).getBook());
        assertEquals(5, library.getTotalCopies());
    }

    @Test
    void nullComparatorShouldBeRejected() {
        final Library library = TextFileStorageTest.sampleLibrary();
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                library.getSortedBooks(null);
            }
        });
        assertTrue(e.getMessage().contains("Comparator"));
    }

    private static List<Comparator<Book>> criteria() {
        return Arrays.asList(BookComparators.BY_TITLE, BookComparators.BY_AUTHOR, BookComparators.BY_YEAR_DESC,
                BookComparators.BY_PRICE_ASC, BookComparators.BY_TYPE);
    }
}
