package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Інтеграційні автотести зі справжньою базою даних. Виконуються лише тоді, коли шлях до
 * конфігураційного файлу передано Maven: {@code mvn test -Ddb.config=db.properties};
 * інакше пропускаються. Створені тестами записи видаляються після кожного тесту.
 */
class BookRepositoryIntegrationTest {

    private DatabaseConfig config;
    private final List<Long> insertedIds = new ArrayList<>();

    @BeforeEach
    void setUp() throws IOException {
        String path = System.getProperty("db.config");
        assumeTrue(path != null && !path.isBlank(), "db.config не задано - інтеграційні тести пропущено");
        config = DatabaseConfig.load(Paths.get(path));
    }

    @AfterEach
    void cleanUp() throws SQLException {
        if (config == null || insertedIds.isEmpty()) {
            return;
        }
        try (Connection connection = DriverManager.getConnection(config.url(), config.user(), config.password());
             PreparedStatement delete = connection.prepareStatement("DELETE FROM books WHERE id = ?")) {
            for (Long id : insertedIds) {
                delete.setLong(1, id);
                delete.executeUpdate();
            }
        }
    }

    @Test
    void insertShouldStoreEveryTypeWithCorrectDiscriminator() throws SQLException {
        try (BookRepository repository = new BookRepository(config);
             Connection connection = DriverManager.getConnection(config.url(), config.user(), config.password());
             PreparedStatement select = connection.prepareStatement(
                     "SELECT type, title, quantity, file_format, cover_type, narrator, grade_level FROM books WHERE id = ?")) {
            int before = repository.count();
            int quantity = 1;
            for (Book book : BookFactoryTest.allTypes()) {
                long id = repository.insert(book, quantity);
                insertedIds.add(id);
                select.setLong(1, id);
                try (ResultSet row = select.executeQuery()) {
                    assertTrue(row.next());
                    assertEquals(book.getClass().getSimpleName(), row.getString("type"));
                    assertEquals(book.getTitle(), row.getString("title"));
                    assertEquals(quantity, row.getInt("quantity"));
                    assertEquals(book instanceof EBook, row.getString("file_format") != null);
                    assertEquals(book instanceof PaperBook, row.getString("cover_type") != null);
                    assertEquals(book instanceof AudioBook, row.getString("narrator") != null);
                    row.getInt("grade_level");
                    assertEquals(book instanceof Textbook, !row.wasNull());
                }
                quantity++;
            }
            assertEquals(before + 5, repository.count());
        }
    }

    @Test
    void textWithQuotesShouldBeStoredAsIs() throws SQLException {
        Book book = new Book("Robert'); DROP TABLE books; --", "О'Генрі", 2000, 10.0, 10, Genre.OTHER);
        try (BookRepository repository = new BookRepository(config);
             Connection connection = DriverManager.getConnection(config.url(), config.user(), config.password());
             PreparedStatement select = connection.prepareStatement("SELECT title, author FROM books WHERE id = ?")) {
            long id = repository.insert(book, 1);
            insertedIds.add(id);
            select.setLong(1, id);
            try (ResultSet row = select.executeQuery()) {
                assertTrue(row.next());
                assertEquals(book.getTitle(), row.getString("title"));
                assertEquals("О'Генрі", row.getString("author"));
            }
        }
    }

    @Test
    void wrongPasswordShouldGiveSqlException() {
        DatabaseConfig wrong = new DatabaseConfig(config.url(), config.user(), config.password() + "_wrong");
        assertThrows(SQLException.class, () -> new BookRepository(wrong));
    }
}
