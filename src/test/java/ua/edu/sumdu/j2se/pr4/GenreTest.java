package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для перерахування Genre.
 */
class GenreTest {

    @Test
    void fromNumberShouldReturnGenreByPosition() {
        assertEquals(Genre.FICTION, Genre.fromNumber(1));
        assertEquals(Genre.OTHER, Genre.fromNumber(Genre.values().length));
    }

    @Test
    void fromNumberShouldRejectOutOfRange() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                Genre.fromNumber(0);
            }
        });
        assertThrows(IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() throws Throwable {
                        Genre.fromNumber(Genre.values().length + 1);
                    }
                });
    }

    @Test
    void displayNameShouldBeUsedInToString() {
        assertEquals("Фентезі", Genre.FANTASY.getDisplayName());
        assertEquals("Фентезі", Genre.FANTASY.toString());
    }
}
