package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для відновлення об'єктів з полів (BookFactory) та toFieldMap().
 */
class BookFactoryTest {

    static List<Book> allTypes() {
        List<Book> books = new ArrayList<>();
        books.add(new PaperBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION,
                CoverType.HARDCOVER, 900));
        books.add(new EBook("Clean Code", "Robert Martin", 2019, 450.0, 464, Genre.TECHNOLOGY,
                FileFormat.PDF, 12.5));
        books.add(new PaperBook("Тигролови", "Іван Багряний", 2021, 280.5, 304, Genre.FICTION,
                CoverType.HARDCOVER, 520));
        books.add(new AudioBook("Інститут", "Стівен Кінг", 2019, 399.0, 576, Genre.FANTASY,
                "Олексій Богданович", 1145));
        books.add(new Textbook("Алгебра", "Олександр Істер", 2022, 260.0, 256, Genre.SCIENCE,
                CoverType.HARDCOVER, 450, "Математика", 8));
        return books;
    }

    private static Map<String, String> asText(Book book) {
        Map<String, String> text = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : book.toFieldMap().entrySet()) {
            text.put(e.getKey(), String.valueOf(e.getValue()));
        }
        return text;
    }

    @Test
    void fieldMapShouldMatchFieldNamesOfEachType() {
        for (Book book : allTypes()) {
            String type = book.getClass().getSimpleName();
            assertEquals(type, book.toFieldMap().get("type"));
            assertEquals(BookFactory.fieldNames(type), new ArrayList<>(book.toFieldMap().keySet()));
        }
    }

    @Test
    void shouldRecreateEqualObjectOfSameClass() {
        for (Book book : allTypes()) {
            Book restored = BookFactory.create(asText(book));
            assertEquals(book.getClass(), restored.getClass());
            assertEquals(book, restored);
        }
    }

    @Test
    void shouldRejectUnknownType() {
        Map<String, String> fields = asText(allTypes().get(0));
        fields.put("type", "Magazine");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                BookFactory.create(fields);
            }
        });
        assertTrue(e.getMessage().contains("Magazine"));
    }

    @Test
    void shouldRejectMissingOrUnknownField() {
        Map<String, String> missing = asText(allTypes().get(1));
        missing.remove("fileSizeMb");
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                BookFactory.create(missing);
            }
        });
        Map<String, String> extra = asText(allTypes().get(0));
        extra.put("color", "red");
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                BookFactory.create(extra);
            }
        });
    }

    @Test
    void shouldRejectBadNumbersAndEnums() {
        Map<String, String> badYear = asText(allTypes().get(0));
        badYear.put("year", "двадцять");
        assertTrue(assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                BookFactory.create(badYear);
            }
        }).getMessage().contains("year"));
        Map<String, String> badGenre = asText(allTypes().get(0));
        badGenre.put("genre", "POETRY");
        assertTrue(assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                BookFactory.create(badGenre);
            }
        }).getMessage().contains("FICTION"));
    }

    @Test
    void shouldApplyClassValidation() {
        Map<String, String> badGrade = asText(allTypes().get(4));
        badGrade.put("gradeLevel", "15");
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                BookFactory.create(badGrade);
            }
        });
        Map<String, String> emptyTitle = asText(allTypes().get(3));
        emptyTitle.put("title", " ");
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                BookFactory.create(emptyTitle);
            }
        });
    }
}
