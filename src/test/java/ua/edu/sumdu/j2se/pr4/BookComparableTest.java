package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для абстрактного класу Book та його природного порядку (інтерфейс Comparable).
 */
class BookComparableTest {

    private static Book titled(String title) {
        return new SimpleBook(title, "Автор", 2020, 100.0, 100, Genre.OTHER);
    }

    private static List<String> titlesOf(List<Book> books) {
        List<String> titles = new ArrayList<>();
        for (Book book : books) {
            titles.add(book.getTitle());
        }
        return titles;
    }

    @Test
    void bookShouldBeAbstractAndImplementComparable() throws NoSuchMethodException {
        assertTrue(Modifier.isAbstract(Book.class.getModifiers()));
        assertTrue(Comparable.class.isAssignableFrom(Book.class));
        assertTrue(Modifier.isAbstract(Book.class.getMethod("getType").getModifiers()));
        assertFalse(Modifier.isAbstract(PaperBook.class.getModifiers()));
        assertFalse(Modifier.isAbstract(Textbook.class.getModifiers()));
    }

    @Test
    void factoryShouldRejectAbstractType() {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("type", "Book");
        fields.put("title", "Кобзар");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                BookFactory.create(fields);
            }
        });
        assertTrue(e.getMessage().contains("абстрактний клас"));
    }

    @Test
    void shouldSortByTitleInUkrainianAlphabetOrder() {
        List<Book> books = new ArrayList<>();
        for (String title : Arrays.asList("Яр", "Їжак", "Ґудзик", "Іліада", "Zorro", "Єва", "Гра", "Абетка", "Илько")) {
            books.add(titled(title));
        }
        Collections.sort(books);
        assertEquals(Arrays.asList("Zorro", "Абетка", "Гра", "Ґудзик", "Єва", "Илько", "Іліада", "Їжак", "Яр"),
                titlesOf(books));
    }

    @Test
    void titleComparisonShouldIgnoreCaseBeforeOtherDifferences() {
        List<Book> books = new ArrayList<>(Arrays.asList(titled("Кобзар 2"), titled("кобзар"), titled("Абетка"),
                titled("Кобзар")));
        Collections.sort(books);
        assertEquals(Arrays.asList("Абетка", "кобзар", "Кобзар", "Кобзар 2"), titlesOf(books));
    }

    @Test
    void equalTitlesShouldBeOrderedByAuthorThenYearThenClass() {
        Book shevchenko2020 = new PaperBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION,
                CoverType.HARDCOVER, 900);
        Book shevchenko2014 = new PaperBook("Кобзар", "Тарас Шевченко", 2014, 900.0, 640, Genre.FICTION,
                CoverType.HARDCOVER, 1800);
        Book ebook2014 = new EBook("Кобзар", "Тарас Шевченко", 2014, 120.0, 720, Genre.FICTION,
                FileFormat.EPUB, 1.0);
        Book anthology = new EBook("Кобзар", "Антологія", 2024, 50.0, 100, Genre.FICTION, FileFormat.PDF, 2.0);
        List<Book> books = new ArrayList<>(Arrays.asList(shevchenko2020, shevchenko2014, ebook2014, anthology));
        Collections.sort(books);
        assertSame(anthology, books.get(0));
        assertSame(ebook2014, books.get(1));
        assertSame(shevchenko2014, books.get(2));
        assertSame(shevchenko2020, books.get(3));
    }

    @Test
    void booksOfDifferentClassesShouldBeComparedByTitle() {
        Book ebook = new EBook("Б", "Автор", 2020, 10.0, 10, Genre.OTHER, FileFormat.PDF, 1.0);
        Book paper = new PaperBook("А", "Автор", 2020, 10.0, 10, Genre.OTHER, CoverType.PAPERBACK, 100);
        assertTrue(paper.compareTo(ebook) < 0);
        assertTrue(ebook.compareTo(paper) > 0);
    }

    @Test
    void compareToShouldFollowComparableContract() {
        List<Book> books = new ArrayList<>(BookFactoryTest.allTypes());
        books.add(titled("Кобзар"));
        books.add(titled("кобзар"));
        for (Book a : books) {
            assertEquals(0, a.compareTo(a));
            for (Book b : books) {
                assertEquals(Integer.signum(a.compareTo(b)), -Integer.signum(b.compareTo(a)));
                for (Book c : books) {
                    if (a.compareTo(b) < 0 && b.compareTo(c) < 0) {
                        assertTrue(a.compareTo(c) < 0);
                    }
                }
            }
        }
        assertThrows(NullPointerException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                titled("A").compareTo(null);
            }
        });
    }

    @Test
    void sortingShouldBeIndependentOfInitialOrder() {
        List<Book> books = new ArrayList<>(BookFactoryTest.allTypes());
        List<Book> reversed = new ArrayList<>(books);
        Collections.reverse(reversed);
        Collections.sort(books);
        Collections.sort(reversed);
        assertEquals(books, reversed);
        assertEquals(Arrays.asList("Clean Code", "Алгебра", "Інститут", "Кобзар", "Тигролови"), titlesOf(books));
    }
}
