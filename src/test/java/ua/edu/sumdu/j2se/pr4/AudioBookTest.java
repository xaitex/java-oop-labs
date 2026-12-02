package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для похідного класу AudioBook.
 */
class AudioBookTest {

    private AudioBook create() {
        return new AudioBook("Тигролови", "Іван Багряний", 2021, 199.0, 304, Genre.FICTION,
                "Олексій Богданович", 545);
    }

    @Test
    void shouldCreateAudioBookWithBaseAndOwnFields() {
        AudioBook book = create();
        assertEquals("Тигролови", book.getTitle());
        assertEquals("Олексій Богданович", book.getNarrator());
        assertEquals(545, book.getDurationMinutes());
    }

    @Test
    void shouldFormatDuration() {
        assertEquals("9 год 05 хв", create().getFormattedDuration());
        AudioBook shortBook = new AudioBook("A", "B", 2000, 10.0, 10, Genre.OTHER, "N", 45);
        assertEquals("0 год 45 хв", shortBook.getFormattedDuration());
    }

    @Test
    void shouldRejectInvalidOwnFields() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new AudioBook("A", "B", 2000, 10.0, 10, Genre.OTHER, "  ", 60);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new AudioBook("A", "B", 2000, 10.0, 10, Genre.OTHER, null, 60);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new AudioBook("A", "B", 2000, 10.0, 10, Genre.OTHER, "N", 0);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new AudioBook("A", "B", 2000, 10.0, 10, Genre.OTHER, "N", 6001);
            }
        });
        AudioBook book = create();
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setDurationMinutes(-1);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                book.setNarrator("");
            }
        });
    }

    @Test
    void shouldValidateBaseFieldsThroughSuperConstructor() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new AudioBook("", "B", 2000, 10.0, 10, Genre.OTHER, "N", 60);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new AudioBook("A", "B", 1000, 10.0, 10, Genre.OTHER, "N", 60);
            }
        });
    }

    @Test
    void shouldOverrideTypeAndToString() {
        AudioBook book = create();
        assertEquals("Аудіокнига", book.getType());
        String text = book.toString();
        assertTrue(text.startsWith("AudioBook{"));
        assertTrue(text.contains("narrator='Олексій Богданович'"));
        assertTrue(text.contains("duration=9 год 05 хв"));
    }

    @Test
    void equalsShouldConsiderOwnFields() {
        AudioBook first = create();
        AudioBook second = create();
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        second.setDurationMinutes(600);
        assertNotEquals(first, second);
    }
}
