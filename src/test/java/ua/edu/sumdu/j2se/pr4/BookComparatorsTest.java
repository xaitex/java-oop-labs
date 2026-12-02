package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для критеріїв сортування - лямбда-виразів {@link BookComparators},
 * що реалізують функціональний інтерфейс {@link Comparator}.
 */
class BookComparatorsTest {

    private static List<Comparator<Book>> all() {
        return Arrays.asList(BookComparators.BY_TITLE, BookComparators.BY_AUTHOR, BookComparators.BY_YEAR_DESC,
                BookComparators.BY_PRICE_ASC, BookComparators.BY_TYPE);
    }

    private static List<String> titlesOf(List<Book> books) {
        List<String> titles = new ArrayList<>();
        for (Book book : books) {
            titles.add(book.getTitle());
        }
        return titles;
    }

    private static List<String> sortedTitles(Comparator<Book> comparator) {
        List<Book> books = new ArrayList<>(BookFactoryTest.allTypes());
        Collections.sort(books, comparator);
        return titlesOf(books);
    }

    @Test
    void everyCriterionShouldBeLambdaNotAnonymousClass() {
        for (Comparator<Book> comparator : all()) {
            Class<?> type = comparator.getClass();
            assertTrue(type.isSynthetic(), type.getName());
            assertTrue(type.isHidden(), type.getName());
            assertFalse(type.isAnonymousClass(), type.getName());
            assertTrue(type.getName().contains("$$Lambda"), type.getName());
            assertTrue(Comparator.class.isAssignableFrom(type));
        }
        assertThrows(ClassNotFoundException.class, () -> Class.forName(BookComparators.class.getName() + "$1"));
    }

    @Test
    void byTitleShouldMatchNaturalOrder() {
        assertEquals(Arrays.asList("Clean Code", "Алгебра", "Інститут", "Кобзар", "Тигролови"),
                sortedTitles(BookComparators.BY_TITLE));
    }

    @Test
    void byAuthorShouldUseUkrainianAlphabet() {
        assertEquals(Arrays.asList("Clean Code", "Тигролови", "Алгебра", "Інститут", "Кобзар"),
                sortedTitles(BookComparators.BY_AUTHOR));
    }

    @Test
    void byYearShouldPutNewestFirstAndSameYearByTitle() {
        assertEquals(Arrays.asList("Алгебра", "Тигролови", "Кобзар", "Clean Code", "Інститут"),
                sortedTitles(BookComparators.BY_YEAR_DESC));
    }

    @Test
    void byPriceShouldPutCheapestFirst() {
        assertEquals(Arrays.asList("Алгебра", "Тигролови", "Кобзар", "Інститут", "Clean Code"),
                sortedTitles(BookComparators.BY_PRICE_ASC));
    }

    @Test
    void byTypeShouldGroupBooksOfOneTypeAndSortThemByTitle() {
        assertEquals(Arrays.asList("Інститут", "Clean Code", "Кобзар", "Тигролови", "Алгебра"),
                sortedTitles(BookComparators.BY_TYPE));
    }

    @Test
    void equalMainKeyShouldFallBackToTitle() {
        Book b = new PaperBook("Б", "Автор", 2020, 100.0, 10, Genre.OTHER, CoverType.PAPERBACK, 100);
        Book a = new EBook("А", "автор", 2020, 100.0, 10, Genre.OTHER, FileFormat.PDF, 1.0);
        Book c = new PaperBook("В", "Автор", 2020, 100.0, 10, Genre.OTHER, CoverType.PAPERBACK, 100);
        List<Book> books = new ArrayList<>(Arrays.asList(c, b));
        Collections.sort(books, BookComparators.BY_PRICE_ASC);
        assertEquals(Arrays.asList("Б", "В"), titlesOf(books));
        books = new ArrayList<>(Arrays.asList(c, b, a));
        Collections.sort(books, BookComparators.BY_YEAR_DESC);
        assertEquals(Arrays.asList("А", "Б", "В"), titlesOf(books));
        assertTrue(BookComparators.BY_AUTHOR.compare(a, b) < 0, "«автор» і «Автор»: малі літери першими");
    }

    @Test
    void booksWithAllKeysEqualShouldBeOrderedByTitleForEveryCriterion() {
        List<Book> books = new ArrayList<>();
        for (String title : Arrays.asList("Яр", "Абетка", "Їжак", "Ґудзик")) {
            books.add(new PaperBook(title, "Автор", 2020, 100.0, 10, Genre.OTHER, CoverType.PAPERBACK, 100));
        }
        for (Comparator<Book> comparator : all()) {
            List<Book> sorted = new ArrayList<>(books);
            sorted.sort(comparator);
            assertEquals(Arrays.asList("Абетка", "Ґудзик", "Їжак", "Яр"), titlesOf(sorted));
        }
    }

    @Test
    void lambdaShouldGiveSameOrderAsAnonymousClassFromPreviousLab() {
        Comparator<Book> anonymousByYear = new Comparator<Book>() {
            @Override
            public int compare(Book o1, Book o2) {
                int result = Integer.compare(o2.getYear(), o1.getYear());
                if (result == 0) {
                    result = o1.compareTo(o2);
                }
                return result;
            }
        };
        List<Book> expected = new ArrayList<>(BookFactoryTest.allTypes());
        List<Book> actual = new ArrayList<>(expected);
        Collections.sort(expected, anonymousByYear);
        Collections.sort(actual, BookComparators.BY_YEAR_DESC);
        assertEquals(expected, actual);
    }

    @Test
    void everyComparatorShouldFollowComparatorContract() {
        List<Book> books = new ArrayList<>(BookFactoryTest.allTypes());
        books.add(new SimpleBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION));
        books.add(new EBook("Кобзар", "Антологія", 2024, 50.0, 100, Genre.FICTION, FileFormat.PDF, 2.0));
        for (Comparator<Book> comparator : all()) {
            for (Book x : books) {
                assertEquals(0, comparator.compare(x, x));
                for (Book y : books) {
                    assertEquals(Integer.signum(comparator.compare(x, y)), -Integer.signum(comparator.compare(y, x)));
                    for (Book z : books) {
                        if (comparator.compare(x, y) < 0 && comparator.compare(y, z) < 0) {
                            assertTrue(comparator.compare(x, z) < 0);
                        }
                    }
                }
            }
        }
    }

    @Test
    void resultShouldNotDependOnInitialOrder() {
        for (Comparator<Book> comparator : all()) {
            List<Book> books = new ArrayList<>(BookFactoryTest.allTypes());
            List<Book> reversed = new ArrayList<>(books);
            Collections.reverse(reversed);
            Collections.sort(books, comparator);
            reversed.sort(comparator);
            assertEquals(books, reversed);
        }
    }

    @Test
    void comparingWithNullShouldThrow() {
        Book book = BookFactoryTest.allTypes().get(0);
        for (Comparator<Book> comparator : all()) {
            assertThrows(NullPointerException.class, () -> comparator.compare(book, null));
            assertThrows(NullPointerException.class, () -> comparator.compare(null, book));
        }
    }
}
