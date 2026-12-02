package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для модифікації та видалення книг у агрегуючому класі {@link Library}
 * (методи {@code update}, {@code updateQuantity}, {@code delete}) і для створення зміненої копії
 * книги {@link BookFactory#withField(Book, String, String)}.
 */
class LibraryUpdateDeleteTest {

    @TempDir
    Path dir;

    private Library library;
    private List<Book> books;

    @BeforeEach
    void setUp() {
        library = TextFileStorageTest.sampleLibrary();
        books = new ArrayList<>();
        for (LibraryItem item : library.getItems()) {
            books.add(item.getBook());
        }
    }

    private static Book kobzar() {
        return new PaperBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION, CoverType.HARDCOVER, 900);
    }

    @Test
    void updateShouldReplaceBookAndKeepQuantityUuidAndOrder() {
        Book old = books.get(2);
        UUID uuid = old.getUuid();
        int quantity = library.getQuantity(old);
        Book changed = BookFactory.withField(old, "price", "199,90");
        assertTrue(library.update(old, changed));
        LibraryItem item = library.getItems().get(2);
        assertSame(changed, item.getBook());
        assertEquals(199.9, item.getBook().getPrice());
        assertEquals(quantity, item.getQuantity());
        assertEquals(uuid, item.getUuid());
        assertEquals(5, library.size());
        assertEquals(0, library.getQuantity(old), "старих даних у фонді більше немає");
        for (int i = 0; i < books.size(); i++) {
            if (i != 2) {
                assertSame(books.get(i), library.getItems().get(i).getBook());
            }
        }
    }

    @Test
    void updateShouldAcceptEqualObjectAndOtherUuid() {
        Book sameData = kobzar();
        assertNotEquals(books.get(0).getUuid(), sameData.getUuid());
        Book renamed = kobzar();
        renamed.setTitle("Кобзар (ювілейне видання)");
        assertTrue(library.update(sameData, renamed));
        assertEquals("Кобзар (ювілейне видання)", library.getItems().get(0).getBook().getTitle());
        assertEquals(books.get(0).getUuid(), library.getItems().get(0).getUuid(), "UUID запису не змінюється");
        assertEquals(1, library.searchByTitle("ювілейне").size());
        assertEquals(1, library.searchByTitle("Тигролови").size());
    }

    @Test
    void updateShouldThrowWhenBookNotFound() {
        Book missing = new PaperBook("Енеїда", "Іван Котляревський", 2019, 199.9, 312, Genre.FICTION,
                CoverType.HARDCOVER, 650);
        assertThrows(BookNotFoundException.class, () -> library.update(missing, kobzar()));
        assertThrows(BookNotFoundException.class, () -> new Library("Порожня", "Суми").update(missing, kobzar()));
        assertEquals(5, library.size());
        assertSame(books.get(0), library.getItems().get(0).getBook());
    }

    @Test
    void updateShouldWorkForOneElementAndUnchangedData() {
        Library single = new Library("Бібліотека", "Суми");
        Book book = kobzar();
        single.addNewBook(book, 2);
        assertTrue(single.update(book, kobzar()));
        assertEquals(1, single.size());
        assertEquals(2, single.getTotalCopies());
        assertEquals(book.getUuid(), single.getItems().get(0).getUuid());
    }

    @Test
    void updateShouldRejectNullAndDuplicateOfAnotherItem() {
        assertThrows(IllegalArgumentException.class, () -> library.update(null, kobzar()));
        assertThrows(IllegalArgumentException.class, () -> library.update(books.get(0), null));
        Book copyOfCleanCode = BookFactory.withField(books.get(1), "title", "Clean Code");
        assertEquals(books.get(1), copyOfCleanCode);
        DuplicateBookException e = assertThrows(DuplicateBookException.class,
                () -> library.update(books.get(0), copyOfCleanCode));
        assertTrue(e.getMessage().contains("вже є"));
        assertSame(books.get(0), library.getItems().get(0).getBook(), "після помилки книга не змінилась");
    }

    @Test
    void updateQuantityShouldChangeOnlyCopies() {
        assertTrue(library.updateQuantity(books.get(4), 30));
        assertEquals(30, library.getQuantity(books.get(4)));
        assertEquals(1 + 2 + 3 + 4 + 30, library.getTotalCopies());
        assertTrue(library.updateQuantity(books.get(4), Library.MAX_QUANTITY));
        assertThrows(IllegalArgumentException.class, () -> library.updateQuantity(books.get(4), 0));
        assertThrows(IllegalArgumentException.class, () -> library.updateQuantity(books.get(4), -3));
        assertThrows(IllegalArgumentException.class,
                () -> library.updateQuantity(books.get(4), Library.MAX_QUANTITY + 1));
        assertThrows(IllegalArgumentException.class, () -> library.updateQuantity(null, 1));
        Book missing = BookFactory.withField(books.get(0), "year", "1999");
        assertThrows(BookNotFoundException.class, () -> library.updateQuantity(missing, 5));
    }

    @Test
    void deleteShouldRemoveBookAndKeepOrderOfOthers() {
        assertTrue(library.delete(books.get(1)));
        assertEquals(4, library.size());
        assertEquals(1 + 3 + 4 + 5, library.getTotalCopies());
        assertSame(books.get(0), library.getItems().get(0).getBook());
        assertSame(books.get(2), library.getItems().get(1).getBook());
        assertNull(library.findByUuid(books.get(1).getUuid()));
        assertThrows(BookNotFoundException.class, () -> library.delete(books.get(1)),
                "повторне видалення - книги вже немає");
    }

    @Test
    void deleteShouldFindBookByEqualsAndThrowIfAbsent() {
        assertTrue(library.delete(kobzar()), "пошук через equals(), а не за посиланням");
        assertEquals(4, library.size());
        assertThrows(BookNotFoundException.class, () -> library.delete(kobzar()));
        assertThrows(BookNotFoundException.class, () -> new Library("Порожня", "Суми").delete(kobzar()));
        assertThrows(IllegalArgumentException.class, () -> library.delete(null));
    }

    @Test
    void deletingAllBooksShouldGiveEmptyLibraryThatAcceptsNewBooks() {
        for (Book book : books) {
            assertTrue(library.delete(book));
        }
        assertTrue(library.isEmpty());
        assertEquals(0, library.getTotalCopies());
        assertThrows(BookNotFoundException.class, () -> library.delete(books.get(0)));
        assertEquals(2, library.addNewBook(books.get(0), 2));
        assertEquals(1, library.size());
    }

    @Test
    void withFieldShouldMakeValidatedCopyWithSameClassAndUuid() {
        Book textbook = books.get(4);
        Book copy = BookFactory.withField(textbook, "gradeLevel", "11");
        assertInstanceOf(Textbook.class, copy);
        assertEquals(11, ((Textbook) copy).getGradeLevel());
        assertEquals(8, ((Textbook) textbook).getGradeLevel(), "оригінал не змінюється");
        assertEquals(textbook.getUuid(), copy.getUuid());
        assertEquals(Genre.FANTASY, BookFactory.withField(books.get(0), "genre", "FANTASY").getGenre());
        assertEquals(CoverType.PAPERBACK,
                ((PaperBook) BookFactory.withField(books.get(0), "coverType", "PAPERBACK")).getCoverType());
    }

    @Test
    void withFieldShouldRejectInvalidValuesAndFields() {
        Book book = books.get(0);
        String[][] invalid = {{"year", "abc"}, {"year", "1200"}, {"price", "-5"}, {"pages", "0"},
            {"title", "   "}, {"genre", "POEMS"}, {"weightGrams", "1.5"}, {"type", "EBook"}, {"uuid", UUID.randomUUID()
                .toString()}, {"fileFormat", "PDF"}};
        for (String[] pair : invalid) {
            assertThrows(IllegalArgumentException.class, () -> BookFactory.withField(book, pair[0], pair[1]),
                    pair[0] + "=" + pair[1]);
        }
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> BookFactory.withField(book, "year", "abc"));
        assertTrue(BookFactory.withLabels(e.getMessage()).contains("«Рік видання»"));
        assertEquals("Рік видання", BookFactory.fieldLabel("year"));
        assertFalse(BookFactory.editableFields("EBook").contains("uuid"));
    }

    @Test
    void changesShouldBeSavedAndLoadedFromFile() throws IOException {
        library.update(books.get(0), BookFactory.withField(books.get(0), "author", "Т. Г. Шевченко"));
        library.delete(books.get(3));
        library.updateQuantity(books.get(1), 7);
        TextFileStorage storage = new TextFileStorage(dir.resolve("input.txt"));
        storage.save(library);
        Library loaded = storage.load().library();
        assertEquals(4, loaded.size());
        assertEquals("Т. Г. Шевченко", loaded.getItems().get(0).getBook().getAuthor());
        assertEquals(books.get(0).getUuid(), loaded.getItems().get(0).getUuid());
        assertEquals(7, loaded.getItems().get(1).getQuantity());
        assertNull(loaded.findByUuid(books.get(3).getUuid()));
    }
}
