package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для перетворення книг на значення стовпців таблиці books
 * та обробки помилок підключення (без справжньої бази даних).
 */
class BookRepositoryTest {

    @Test
    void columnNamesShouldMapToFieldNames() {
        assertEquals("type", BookRepository.toFieldName("type"));
        assertEquals("fileSizeMb", BookRepository.toFieldName("file_size_mb"));
        assertEquals("gradeLevel", BookRepository.toFieldName("grade_level"));
    }

    @Test
    void everyFieldOfEveryTypeShouldHaveColumn() {
        for (Book book : BookFactoryTest.allTypes()) {
            Map<String, Object> values = BookRepository.toColumnValues(book, 1);
            for (Map.Entry<String, Object> field : book.toFieldMap().entrySet()) {
                boolean found = false;
                for (String column : BookRepository.COLUMNS) {
                    if (BookRepository.toFieldName(column).equals(field.getKey())) {
                        found = true;
                    }
                }
                assertTrue(found, "немає стовпця для поля " + field.getKey());
            }
            assertEquals(BookRepository.COLUMNS.size(), values.size());
        }
    }

    @Test
    void typeColumnShouldBeConcreteClassAndOtherSubclassFieldsNull() {
        List<Book> books = BookFactoryTest.allTypes();
        Map<String, Object> ebook = BookRepository.toColumnValues(books.get(1), 3);
        assertEquals("EBook", ebook.get("type"));
        assertEquals("PDF", ebook.get("file_format"));
        assertEquals(12.5, ebook.get("file_size_mb"));
        assertEquals(3, ebook.get("quantity"));
        assertNull(ebook.get("cover_type"));
        assertNull(ebook.get("narrator"));
        assertNull(ebook.get("grade_level"));

        Map<String, Object> textbook = BookRepository.toColumnValues(books.get(4), 1);
        assertEquals("Textbook", textbook.get("type"));
        assertEquals("HARDCOVER", textbook.get("cover_type"));
        assertNotNull(textbook.get("subject"));
        assertNotNull(textbook.get("grade_level"));
        assertNull(textbook.get("file_format"));

        Map<String, Object> book = BookRepository.toColumnValues(books.get(0), 1);
        assertEquals("Book", book.get("type"));
        assertEquals("FICTION", book.get("genre"));
        assertEquals(0, new BigDecimal("350.0").compareTo((BigDecimal) book.get("price")));
        for (String column : BookRepository.COLUMNS.subList(8, BookRepository.COLUMNS.size())) {
            assertNull(book.get(column), column);
        }
    }

    @Test
    void shouldRejectInvalidArguments() {
        Book book = BookFactoryTest.allTypes().get(0);
        assertThrows(IllegalArgumentException.class, () -> BookRepository.toColumnValues(null, 1));
        assertThrows(IllegalArgumentException.class, () -> BookRepository.toColumnValues(book, 0));
        assertThrows(IllegalArgumentException.class, () -> new BookRepository(null));
    }

    @Test
    void unknownDriverShouldGiveSqlException() {
        DatabaseConfig config = new DatabaseConfig("jdbc:unknown://localhost/db", "user", "");
        assertThrows(SQLException.class, () -> new BookRepository(config));
    }
}
