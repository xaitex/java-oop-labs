package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для похідного класу EBook.
 */
class EBookTest {

    private EBook create() {
        return new EBook("Dune", "Frank Herbert", 1965, 300.0, 600, Genre.FANTASY,
                FileFormat.EPUB, 3.5);
    }

    @Test
    void shouldCreateEBookWithBaseAndOwnFields() {
        EBook book = create();
        assertEquals("Dune", book.getTitle());
        assertEquals(Genre.FANTASY, book.getGenre());
        assertEquals(FileFormat.EPUB, book.getFileFormat());
        assertEquals(3.5, book.getFileSizeMb(), 0.0001);
    }

    @Test
    void shouldRejectInvalidOwnFields() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new EBook("A", "B", 2000, 10.0, 10, Genre.OTHER, null, 1.0);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new EBook("A", "B", 2000, 10.0, 10, Genre.OTHER, FileFormat.PDF, 0);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new EBook("A", "B", 2000, 10.0, 10, Genre.OTHER, FileFormat.PDF, 99999);
            }
        });
        EBook book = create();
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setFileSizeMb(-1);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setFileFormat(null);
            }
        });
    }

    @Test
    void shouldValidateBaseFieldsThroughSuperConstructor() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new EBook("", "B", 2000, 10.0, 10, Genre.OTHER, FileFormat.PDF, 1.0);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new EBook("A", "B", 1200, 10.0, 10, Genre.OTHER, FileFormat.PDF, 1.0);
            }
        });
    }

    @Test
    void shouldOverrideTypeAndToString() {
        EBook book = create();
        assertEquals("Електронна книга", book.getType());
        String text = book.toString();
        assertEquals(true, text.startsWith("EBook{"));
        assertEquals(true, text.contains("format=EPUB"));
        assertEquals(true, text.contains("Dune"));
    }

    @Test
    void equalsShouldConsiderOwnFields() {
        EBook first = create();
        EBook second = create();
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        second.setFileFormat(FileFormat.PDF);
        assertEquals(false, first.equals(second));
    }
}
