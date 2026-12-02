package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для перевірки поліморфізму: об'єкти різних типів в одному списку Book.
 */
class PolymorphismTest {

    private List<Book> createMixedList() {
        List<Book> books = new ArrayList<>();
        books.add(new Book("A", "X", 2000, 10.0, 10, Genre.FICTION));
        books.add(new EBook("B", "Y", 2001, 20.0, 20, Genre.SCIENCE, FileFormat.PDF, 2.0));
        books.add(new PaperBook("C", "Z", 2002, 30.0, 30, Genre.HISTORY, CoverType.PAPERBACK, 300));
        books.add(new AudioBook("D", "W", 2003, 40.0, 40, Genre.FANTASY, "Narrator", 90));
        books.add(new Textbook("E", "V", 2004, 50.0, 50, Genre.SCIENCE, CoverType.HARDCOVER, 400,
                "Фізика", 10));
        return books;
    }

    @Test
    void shouldStoreAllTypesInOneList() {
        assertEquals(5, createMixedList().size());
    }

    @Test
    void shouldCallOverriddenMethodsThroughBaseReference() {
        List<Book> books = createMixedList();
        assertEquals("Книга", books.get(0).getType());
        assertEquals("Електронна книга", books.get(1).getType());
        assertEquals("Паперова книга", books.get(2).getType());
        assertEquals("Аудіокнига", books.get(3).getType());
        assertEquals("Підручник", books.get(4).getType());
    }

    @Test
    void toStringShouldUseActualClassName() {
        List<Book> books = createMixedList();
        assertEquals(true, books.get(0).toString().startsWith("Book{"));
        assertEquals(true, books.get(1).toString().startsWith("EBook{"));
        assertEquals(true, books.get(2).toString().startsWith("PaperBook{"));
        assertEquals(true, books.get(3).toString().startsWith("AudioBook{"));
        assertEquals(true, books.get(4).toString().startsWith("Textbook{"));
    }

    @Test
    void textbookShouldOverridePaperBookMethodsThroughPaperBookReference() {
        PaperBook book = new Textbook("E", "V", 2004, 50.0, 50, Genre.SCIENCE, CoverType.HARDCOVER, 400,
                "Фізика", 10);
        assertEquals("Підручник", book.getType());
        assertTrue(book.toString().contains("weight=400 г, subject='Фізика'"));
    }

    @Test
    void booksOfDifferentTypesShouldNotBeEqual() {
        Book base = new Book("A", "X", 2000, 10.0, 10, Genre.FICTION);
        Book ebook = new EBook("A", "X", 2000, 10.0, 10, Genre.FICTION, FileFormat.PDF, 1.0);
        assertEquals(false, base.equals(ebook));
        assertEquals(false, ebook.equals(base));
    }

    @Test
    void copyConstructorShouldCreateBaseBookFromDerived() {
        EBook ebook = new EBook("A", "X", 2000, 10.0, 10, Genre.FICTION, FileFormat.PDF, 1.0);
        Book copy = new Book(ebook);
        assertEquals("Книга", copy.getType());
        assertEquals("A", copy.getTitle());
    }
}
