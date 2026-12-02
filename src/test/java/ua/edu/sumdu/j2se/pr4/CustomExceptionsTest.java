package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для власних винятків: {@link BookNotFoundException} і {@link DuplicateBookException}
 * (агрегуючий клас {@link Library}) та {@link InvalidFieldValueException} (класи предметної області,
 * {@link BookFactory}). Кидання винятків перевіряється методом {@code assertThrows()}.
 */
class CustomExceptionsTest {

    private Library library;
    private Book kobzar;
    private Book cleanCode;

    @BeforeEach
    void setUp() {
        library = new Library("Наукова бібліотека СумДУ", "м. Суми");
        kobzar = new PaperBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION,
                CoverType.HARDCOVER, 900);
        cleanCode = new EBook("Clean Code", "Robert Martin", 2019, 450.0, 464, Genre.TECHNOLOGY,
                FileFormat.PDF, 12.5);
        library.addNewBook(kobzar, 5);
        library.addNewBook(cleanCode, 3);
    }

    private static Book eneida() {
        return new PaperBook("Енеїда", "Іван Котляревський", 2019, 199.9, 312, Genre.FICTION,
                CoverType.HARDCOVER, 650);
    }

    @Test
    void shouldThrowBookNotFoundExceptionWhenDeletingNonExistingBook() {
        Book missing = eneida();
        BookNotFoundException e = assertThrows(BookNotFoundException.class, () -> {
            library.delete(missing);
        });
        assertSame(missing, e.getBook());
        assertEquals(missing.getUuid(), e.getUuid());
        assertTrue(e.getMessage().contains("Енеїда"), e.getMessage());
        assertEquals(2, library.size(), "фонд не змінився");
    }

    @Test
    void shouldThrowBookNotFoundExceptionWhenUpdatingNonExistingBook() {
        Book missing = eneida();
        Book changed = eneida();
        changed.setYear(2021);
        assertThrows(BookNotFoundException.class, () -> library.update(missing, changed));
        assertEquals(0, library.getQuantity(changed), "нову книгу не додано");
        assertSame(kobzar, library.getItems().get(0).getBook());
    }

    @Test
    void shouldThrowBookNotFoundExceptionWhenChangingQuantityOfNonExistingBook() {
        assertThrows(BookNotFoundException.class, () -> library.updateQuantity(eneida(), 10));
        assertEquals(8, library.getTotalCopies());
    }

    @Test
    void shouldThrowBookNotFoundExceptionForEmptyLibrary() {
        Library empty = new Library("Порожня", "Суми");
        assertThrows(BookNotFoundException.class, () -> empty.delete(kobzar));
        assertThrows(BookNotFoundException.class, () -> empty.update(kobzar, cleanCode));
        assertThrows(BookNotFoundException.class, () -> empty.updateQuantity(kobzar, 1));
        assertThrows(BookNotFoundException.class, () -> empty.getByUuid(kobzar.getUuid()));
        assertTrue(empty.isEmpty());
    }

    @Test
    void shouldThrowBookNotFoundExceptionForUnknownUuid() {
        UUID unknown = UUID.fromString("00000000-0000-4000-8000-000000000000");
        BookNotFoundException e = assertThrows(BookNotFoundException.class, () -> library.getByUuid(unknown));
        assertEquals(unknown, e.getUuid());
        assertNull(e.getBook());
        assertTrue(e.getMessage().contains(unknown.toString()));
        assertSame(cleanCode, library.getByUuid(cleanCode.getUuid()).getBook());
    }

    @Test
    void shouldThrowDuplicateBookExceptionWhenUpdateCreatesDuplicate() {
        Book sameAsCleanCode = new EBook("Clean Code", "Robert Martin", 2019, 450.0, 464, Genre.TECHNOLOGY,
                FileFormat.PDF, 12.5);
        Book secondEdition = new EBook("Clean Code", "Robert Martin", 2020, 450.0, 464, Genre.TECHNOLOGY,
                FileFormat.PDF, 12.5);
        library.addNewBook(secondEdition, 1);
        DuplicateBookException e = assertThrows(DuplicateBookException.class,
                () -> library.update(secondEdition, sameAsCleanCode));
        assertEquals(cleanCode.getUuid(), e.getExistingUuid());
        assertEquals(2020, library.getItems().get(2).getBook().getYear(), "книгу не змінено");
        assertEquals(3, library.size());
    }

    @Test
    void shouldThrowDuplicateBookExceptionWhenUuidIsTaken() {
        Book other = eneida();
        other.restoreUuid(kobzar.getUuid());
        DuplicateBookException e = assertThrows(DuplicateBookException.class, () -> library.addNewBook(other, 1));
        assertEquals(kobzar.getUuid(), e.getExistingUuid());
        assertEquals(2, library.size());
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionFromSetters() {
        InvalidFieldValueException year = assertThrows(InvalidFieldValueException.class, () -> kobzar.setYear(1200));
        assertEquals("year", year.getField());
        assertEquals("1200", year.getValue());
        assertEquals("Рік видання", year.getFieldLabel());
        assertEquals("title", assertThrows(InvalidFieldValueException.class,
                () -> kobzar.setTitle("   ")).getField());
        assertEquals("price", assertThrows(InvalidFieldValueException.class,
                () -> cleanCode.setPrice(-1)).getField());
        assertEquals("fileSizeMb", assertThrows(InvalidFieldValueException.class,
                () -> ((EBook) cleanCode).setFileSizeMb(0)).getField());
        assertEquals(2020, kobzar.getYear(), "після винятку значення не змінилось");
        assertEquals("Кобзар", kobzar.getTitle());
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionFromConstructors() {
        InvalidFieldValueException e = assertThrows(InvalidFieldValueException.class,
                () -> new PaperBook("Кобзар", "Тарас Шевченко", 3000, 350.0, 720, Genre.FICTION,
                        CoverType.HARDCOVER, 900));
        assertEquals("year", e.getField());
        assertEquals("gradeLevel", assertThrows(InvalidFieldValueException.class,
                () -> new Textbook("Алгебра", "Олександр Істер", 2022, 260.0, 256, Genre.SCIENCE,
                        CoverType.HARDCOVER, 450, "Математика", 13)).getField());
        assertEquals("durationMinutes", assertThrows(InvalidFieldValueException.class,
                () -> new AudioBook("Інститут", "Стівен Кінг", 2019, 399.0, 560, Genre.FICTION,
                        "Олег Лепенець", 0)).getField());
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionFromBookFactory() {
        InvalidFieldValueException e = assertThrows(InvalidFieldValueException.class,
                () -> BookFactory.withField(kobzar, "year", "abc"));
        assertEquals("year", e.getField());
        assertEquals("abc", e.getValue());
        assertEquals("genre", assertThrows(InvalidFieldValueException.class,
                () -> BookFactory.withField(kobzar, "genre", "POEMS")).getField());
        assertEquals("price", assertThrows(InvalidFieldValueException.class,
                () -> BookFactory.withField(kobzar, "price", "дорого")).getField());
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionForInvalidQuantity() {
        assertEquals("quantity", assertThrows(InvalidFieldValueException.class,
                () -> library.addNewBook(eneida(), 0)).getField());
        assertEquals("quantity", assertThrows(InvalidFieldValueException.class,
                () -> library.updateQuantity(kobzar, Library.MAX_QUANTITY + 1)).getField());
        assertEquals("quantity", assertThrows(InvalidFieldValueException.class,
                () -> library.addNewBook(kobzar, Library.MAX_QUANTITY)).getField());
        assertEquals(5, library.getQuantity(kobzar));
    }

    @Test
    void customExceptionsShouldFormHierarchy() {
        assertThrows(LibraryException.class, () -> library.delete(eneida()),
                "BookNotFoundException перехоплюється як LibraryException");
        Book other = eneida();
        other.restoreUuid(kobzar.getUuid());
        assertThrows(LibraryException.class, () -> library.addNewBook(other, 1),
                "DuplicateBookException перехоплюється як LibraryException");
        assertThrows(IllegalArgumentException.class, () -> kobzar.setPages(0),
                "InvalidFieldValueException є IllegalArgumentException");
        assertTrue(RuntimeException.class.isAssignableFrom(LibraryException.class));
        assertThrows(IllegalArgumentException.class, () -> library.delete(null),
                "null - звичайний IllegalArgumentException, а не власний виняток");
        assertFalse(assertThrows(IllegalArgumentException.class, () -> library.delete(null))
                instanceof InvalidFieldValueException);
    }
}
