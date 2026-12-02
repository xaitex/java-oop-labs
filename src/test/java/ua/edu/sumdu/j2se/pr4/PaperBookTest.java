package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для похідного класу PaperBook.
 */
class PaperBookTest {

    private PaperBook create() {
        return new PaperBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION,
                CoverType.HARDCOVER, 800);
    }

    @Test
    void shouldCreatePaperBookWithBaseAndOwnFields() {
        PaperBook book = create();
        assertEquals("Кобзар", book.getTitle());
        assertEquals(CoverType.HARDCOVER, book.getCoverType());
        assertEquals(800, book.getWeightGrams());
    }

    @Test
    void shouldRejectInvalidOwnFields() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new PaperBook("A", "B", 2000, 10.0, 10, Genre.OTHER, null, 100);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new PaperBook("A", "B", 2000, 10.0, 10, Genre.OTHER, CoverType.PAPERBACK, 0);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new PaperBook("A", "B", 2000, 10.0, 10, Genre.OTHER, CoverType.PAPERBACK, 50000);
            }
        });
        PaperBook book = create();
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setWeightGrams(-5);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setCoverType(null);
            }
        });
    }

    @Test
    void shouldValidateBaseFieldsThroughSuperConstructor() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new PaperBook("A", "", 2000, 10.0, 10, Genre.OTHER, CoverType.PAPERBACK, 100);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new PaperBook("A", "B", 2000, -1.0, 10, Genre.OTHER, CoverType.PAPERBACK, 100);
            }
        });
    }

    @Test
    void shouldOverrideTypeAndToString() {
        PaperBook book = create();
        assertEquals("Паперова книга", book.getType());
        String text = book.toString();
        assertEquals(true, text.startsWith("PaperBook{"));
        assertEquals(true, text.contains("cover=Тверда"));
        assertEquals(true, text.contains("weight=800"));
    }

    @Test
    void equalsShouldConsiderOwnFields() {
        PaperBook first = create();
        PaperBook second = create();
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        second.setWeightGrams(900);
        assertEquals(false, first.equals(second));
    }
}
