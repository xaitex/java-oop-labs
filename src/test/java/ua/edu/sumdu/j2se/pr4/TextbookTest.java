package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для класу Textbook (похідний від PaperBook).
 */
class TextbookTest {

    private Textbook create() {
        return new Textbook("Алгебра", "Олександр Істер", 2022, 260.0, 256, Genre.SCIENCE,
                CoverType.HARDCOVER, 450, "Математика", 8);
    }

    @Test
    void shouldCreateTextbookWithAllLevelsOfFields() {
        Textbook book = create();
        assertEquals("Алгебра", book.getTitle());
        assertEquals(CoverType.HARDCOVER, book.getCoverType());
        assertEquals(450, book.getWeightGrams());
        assertEquals("Математика", book.getSubject());
        assertEquals(8, book.getGradeLevel());
    }

    @Test
    void shouldBePaperBookAndBook() {
        Textbook book = create();
        assertInstanceOf(PaperBook.class, book);
        assertInstanceOf(Book.class, book);
    }

    @Test
    void shouldDetermineSchoolLevel() {
        Textbook book = create();
        book.setGradeLevel(1);
        assertEquals("початкова школа", book.getSchoolLevel());
        book.setGradeLevel(9);
        assertEquals("базова школа", book.getSchoolLevel());
        book.setGradeLevel(12);
        assertEquals("профільна школа", book.getSchoolLevel());
    }

    @Test
    void shouldRejectInvalidOwnFields() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new Textbook("A", "B", 2000, 10.0, 10, Genre.OTHER, CoverType.PAPERBACK, 100, "", 5);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new Textbook("A", "B", 2000, 10.0, 10, Genre.OTHER, CoverType.PAPERBACK, 100, "Фізика", 0);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new Textbook("A", "B", 2000, 10.0, 10, Genre.OTHER, CoverType.PAPERBACK, 100, "Фізика", 13);
            }
        });
        Textbook book = create();
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setSubject(null);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setGradeLevel(-3);
            }
        });
    }

    @Test
    void shouldValidateParentFieldsThroughSuperConstructor() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new Textbook("A", "B", 2000, 10.0, 10, Genre.OTHER, null, 100, "Фізика", 7);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new Textbook("A", "B", 2000, 10.0, 0, Genre.OTHER, CoverType.PAPERBACK, 100, "Фізика", 7);
            }
        });
    }

    @Test
    void shouldOverrideTypeAndToString() {
        Textbook book = create();
        assertEquals("Підручник", book.getType());
        String text = book.toString();
        assertTrue(text.startsWith("Textbook{"));
        assertTrue(text.contains("cover=Тверда"));
        assertTrue(text.contains("subject='Математика', grade=8 (базова школа)"));
    }

    @Test
    void equalsShouldConsiderOwnFields() {
        Textbook first = create();
        Textbook second = create();
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        second.setSubject("Геометрія");
        assertNotEquals(first, second);
        PaperBook paper = new PaperBook("Алгебра", "Олександр Істер", 2022, 260.0, 256, Genre.SCIENCE,
                CoverType.HARDCOVER, 450);
        assertNotEquals(paper, first);
    }
}
