package ua.edu.sumdu.j2se.pr4.gui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.edu.sumdu.j2se.pr4.Book;
import ua.edu.sumdu.j2se.pr4.CoverType;
import ua.edu.sumdu.j2se.pr4.EBook;
import ua.edu.sumdu.j2se.pr4.FileFormat;
import ua.edu.sumdu.j2se.pr4.Genre;
import ua.edu.sumdu.j2se.pr4.Library;
import ua.edu.sumdu.j2se.pr4.LibraryItem;
import ua.edu.sumdu.j2se.pr4.PaperBook;
import ua.edu.sumdu.j2se.pr4.Textbook;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для логіки графічного інтерфейсу {@link LibraryGuiModel}:
 * додавання книги з полів форми, короткий список і пошук за UUID.
 */
class LibraryGuiModelTest {

    private Library library;
    private LibraryGuiModel model;
    private Book kobzar;

    @BeforeEach
    void setUp() {
        library = new Library("Бібліотека", "Суми");
        kobzar = new PaperBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION, CoverType.HARDCOVER, 900);
        library.addNewBook(kobzar, 5);
        library.addNewBook(new EBook("Clean Code", "Robert Martin", 2019, 450.0, 464, Genre.TECHNOLOGY,
                FileFormat.PDF, 12.5), 3);
        model = new LibraryGuiModel(library);
    }

    private static Map<String, String> paperBookForm(String title) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("title", title);
        values.put("author", "Іван Багряний");
        values.put("year", "2021");
        values.put("price", "280,5");
        values.put("pages", "304");
        values.put("genre", "FICTION");
        values.put("coverType", "PAPERBACK");
        values.put("weightGrams", "520");
        return values;
    }

    @Test
    void formShouldContainFieldsOfChosenTypeWithoutUuid() {
        assertEquals(Arrays.asList("title", "author", "year", "price", "pages", "genre", "fileFormat", "fileSizeMb"),
                LibraryGuiModel.formFields("EBook"));
        List<String> textbook = LibraryGuiModel.formFields("Textbook");
        assertTrue(textbook.containsAll(Arrays.asList("coverType", "weightGrams", "subject", "gradeLevel")));
        assertFalse(textbook.contains("uuid"));
        assertFalse(textbook.contains("type"));
        assertEquals("Рік видання", LibraryGuiModel.label("year"));
        assertEquals("unknown", LibraryGuiModel.label("unknown"));
    }

    @Test
    void addedBookShouldGetUuidAutomaticallyAndAppearInShortList() {
        LibraryItem item = model.addBook("PaperBook", paperBookForm("Тигролови"), "4");
        assertEquals(3, library.size());
        assertNotNull(item.getUuid());
        assertEquals(280.5, item.getBook().getPrice());
        assertSame(item, model.findByUuid(item.getUuid().toString()));
        List<String> lines = model.shortList();
        assertEquals(3, lines.size());
        assertEquals("3. PaperBook: Тигролови (Іван Багряний) | UUID: " + item.getUuid() + " | примірників: 4",
                lines.get(2));
        assertTrue(lines.get(0).startsWith("1. PaperBook: Кобзар (Тарас Шевченко) | UUID: " + kobzar.getUuid()));
        assertFalse(lines.get(0).contains("350"), "короткий список не містить усіх полів");
    }

    @Test
    void addingSameBookShouldIncreaseQuantityAndKeepUuid() {
        LibraryItem first = model.addBook("PaperBook", paperBookForm("Тигролови"), "1");
        LibraryItem second = model.addBook("PaperBook", paperBookForm("Тигролови"), "2");
        assertSame(first, second);
        assertEquals(3, second.getQuantity());
        assertEquals(3, library.size());
    }

    @Test
    void addingTextbookShouldUseExtraFields() {
        Map<String, String> values = paperBookForm("Алгебра");
        values.put("coverType", "HARDCOVER");
        values.put("subject", "Математика");
        values.put("gradeLevel", "8");
        LibraryItem item = model.addBook("Textbook", values, "25");
        assertInstanceOf(Textbook.class, item.getBook());
        assertEquals("Математика", ((Textbook) item.getBook()).getSubject());
    }

    @Test
    void invalidFormShouldBeRejectedWithFieldLabels() {
        Map<String, String> badYear = paperBookForm("Тигролови");
        badYear.put("year", "abc");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> model.addBook("PaperBook", badYear, "1"));
        assertTrue(e.getMessage().contains("«Рік видання»"), e.getMessage());

        Map<String, String> emptyTitle = paperBookForm("   ");
        assertThrows(IllegalArgumentException.class, () -> model.addBook("PaperBook", emptyTitle, "1"));
        assertThrows(IllegalArgumentException.class, () -> model.addBook("PaperBook", paperBookForm("A"), "два"));
        assertThrows(IllegalArgumentException.class, () -> model.addBook("PaperBook", paperBookForm("A"), "0"));
        assertThrows(IllegalArgumentException.class, () -> model.addBook("Comics", paperBookForm("A"), "1"));
        Map<String, String> missing = paperBookForm("A");
        missing.remove("weightGrams");
        assertTrue(assertThrows(IllegalArgumentException.class, () -> model.addBook("PaperBook", missing, "1"))
                .getMessage().contains("«Вага, г»"));
        assertEquals(2, library.size(), "некоректні книги не додаються");
    }

    @Test
    void searchShouldFindBookOrReturnNull() {
        assertSame(library.getItems().get(0), model.findByUuid(" " + kobzar.getUuid() + " "));
        assertSame(library.getItems().get(0), model.findByUuid(kobzar.getUuid().toString().toUpperCase()));
        assertNull(model.findByUuid(UUID.randomUUID().toString()));
    }

    @Test
    void invalidUuidShouldGiveErrorMessage() {
        for (String text : Arrays.asList("", "abc", "1-2-3-4-5", kobzar.getUuid().toString().substring(1))) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> model.findByUuid(text));
            assertTrue(e.getMessage().contains("UUID"));
        }
    }

    @Test
    void detailsShouldContainAllFieldsAndUuid() {
        String text = LibraryGuiModel.details(model.findByUuid(kobzar.getUuid().toString()));
        assertTrue(text.startsWith("Вид книги: Паперова книга (PaperBook)"));
        for (String part : Arrays.asList("UUID: " + kobzar.getUuid(), "Назва: Кобзар", "Автор: Тарас Шевченко",
                "Рік видання: 2020", "Ціна, грн: 350.0", "Сторінок: 720", "Жанр: Художня література (FICTION)",
                "Обкладинка: Тверда (HARDCOVER)", "Вага, г: 900", "Примірників у бібліотеці: 5")) {
            assertTrue(text.contains(part), part);
        }
        String ebook = LibraryGuiModel.details(library.getItems().get(1));
        assertTrue(ebook.contains("Формат файлу: PDF") && ebook.contains("Розмір файлу, МБ: 12.5"));
    }

    @Test
    void emptyLibraryShouldGiveEmptyListAndNotFound() {
        LibraryGuiModel empty = new LibraryGuiModel(Library.createDefault());
        assertTrue(empty.shortList().isEmpty());
        assertNull(empty.findByUuid(kobzar.getUuid().toString()));
        assertThrows(IllegalArgumentException.class, () -> new LibraryGuiModel(null));
    }
}
