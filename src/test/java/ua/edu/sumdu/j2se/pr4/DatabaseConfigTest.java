package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для зчитування параметрів підключення з конфігураційного файлу.
 */
class DatabaseConfigTest {

    @TempDir
    Path dir;

    private Path write(String content) throws IOException {
        Path file = dir.resolve("db.properties");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void shouldLoadAllParameters() throws IOException {
        DatabaseConfig config = DatabaseConfig.load(write(
                "# коментар\ndb.url = jdbc:mysql://localhost:3306/library_db\ndb.user=lab12\ndb.password=secret\n"));
        assertEquals("jdbc:mysql://localhost:3306/library_db", config.url());
        assertEquals("lab12", config.user());
        assertEquals("secret", config.password());
    }

    @Test
    void emptyPasswordShouldBeAllowed() throws IOException {
        DatabaseConfig config = DatabaseConfig.load(write("db.url=jdbc:h2:mem:x\ndb.user=sa\ndb.password=\n"));
        assertEquals("", config.password());
    }

    @Test
    void missingOrInvalidParametersShouldBeRejected() throws IOException {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> DatabaseConfig.load(write("db.user=lab12\ndb.password=x\n")));
        assertTrue(e.getMessage().contains("db.url"));
        assertThrows(IllegalArgumentException.class,
                () -> DatabaseConfig.load(write("db.url=mysql://localhost\ndb.user=lab12\ndb.password=x\n")));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> DatabaseConfig.load(write("db.url=jdbc:mysql://localhost\ndb.user= \ndb.password=x\n")))
                .getMessage().contains("db.user"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> DatabaseConfig.load(write("db.url=jdbc:mysql://localhost\ndb.user=lab12\n")))
                .getMessage().contains("db.password"));
    }

    @Test
    void missingFileShouldThrowIOException() {
        assertThrows(NoSuchFileException.class, () -> DatabaseConfig.load(dir.resolve("none.properties")));
    }

    @Test
    void toStringShouldNotContainPassword() {
        DatabaseConfig config = new DatabaseConfig("jdbc:mysql://localhost/db", "lab12", "secret");
        assertFalse(config.toString().contains("secret"));
        assertTrue(config.toString().contains("lab12"));
    }
}
