package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для JSON-сховища (input.json) та розбирача JsonParser.
 */
class JsonFileStorageTest {

    @TempDir
    Path dir;

    @Test
    void saveThenLoadShouldRestoreAllTypes() throws IOException {
        JsonFileStorage storage = new JsonFileStorage(dir.resolve("input.json"));
        List<Book> books = BookFactoryTest.allTypes();
        storage.save(books);
        LoadResult result = storage.load();
        assertFalse(result.hasErrors());
        assertEquals(books, result.books());
        for (int i = 0; i < books.size(); i++) {
            assertEquals(books.get(i).getClass(), result.books().get(i).getClass());
        }
    }

    @Test
    void savedJsonShouldContainTypeAndUnquotedNumbers() throws IOException {
        Path file = dir.resolve("input.json");
        JsonFileStorage storage = new JsonFileStorage(file);
        storage.save(BookFactoryTest.allTypes());
        String json = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(json.contains("\"type\": \"Textbook\""));
        assertTrue(json.contains("\"fileSizeMb\": 12.5"));
        assertTrue(json.contains("\"gradeLevel\": 8"));
        storage.save(storage.load().books());
        assertEquals(json, Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void shouldHandleSpecialCharactersAndEmptyList() throws IOException {
        JsonFileStorage storage = new JsonFileStorage(dir.resolve("input.json"));
        List<Book> books = new ArrayList<>();
        books.add(new Book("Say \"Hi\" \\ C:\\path", "Автор/Author", 2000, 10.0, 10, Genre.OTHER));
        storage.save(books);
        assertEquals(books, storage.load().books());
        storage.save(new ArrayList<>());
        assertTrue(storage.load().books().isEmpty());
    }

    @Test
    void shouldSkipInvalidObjectsAndKeepValidOnes() throws IOException {
        Path file = dir.resolve("input.json");
        Files.writeString(file, "[\n"
                + "{\"type\":\"Book\",\"title\":\"Кобзар\",\"author\":\"Тарас Шевченко\",\"year\":2020,"
                + "\"price\":350.0,\"pages\":720,\"genre\":\"FICTION\"},\n"
                + "{\"type\":\"Comics\",\"title\":\"X\"},\n"
                + "{\"type\":\"Book\",\"title\":\"A\",\"author\":\"B\",\"year\":true,\"price\":1,\"pages\":1,\"genre\":\"OTHER\"},\n"
                + "{\"type\":\"EBook\",\"title\":\"A\",\"author\":\"B\",\"year\":2000,\"price\":1,\"pages\":1,"
                + "\"genre\":\"OTHER\",\"fileFormat\":\"DOCX\",\"fileSizeMb\":1},\n"
                + "42,\n"
                + "{\"type\":\"Textbook\",\"title\":\"Алгебра\",\"author\":\"Істер\",\"year\":2022,\"price\":260,"
                + "\"pages\":256,\"genre\":\"SCIENCE\",\"coverType\":\"HARDCOVER\",\"weightGrams\":450,"
                + "\"subject\":\"Математика\",\"gradeLevel\":8}\n"
                + "]", StandardCharsets.UTF_8);
        LoadResult result = new JsonFileStorage(file).load();
        assertEquals(2, result.books().size());
        assertInstanceOf(Textbook.class, result.books().get(1));
        assertEquals(4, result.errors().size());
        assertTrue(result.errors().get(0).startsWith("Об'єкт №2:"));
        assertTrue(result.errors().get(1).contains("year"));
        assertTrue(result.errors().get(2).contains("DOCX"));
        assertTrue(result.errors().get(3).contains("JSON-об'єкт"));
    }

    @Test
    void brokenJsonShouldThrowWithPosition() throws IOException {
        Path file = dir.resolve("input.json");
        Files.writeString(file, "[\n  {\"type\": \"Book\",\n   \"title\" \"X\"}\n]", StandardCharsets.UTF_8);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new JsonFileStorage(file).load());
        assertTrue(e.getMessage().contains("рядок 3"));
        Files.writeString(file, "{\"type\": \"Book\"}", StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, () -> new JsonFileStorage(file).load());
    }

    @Test
    void parserShouldReadAllJsonValueKinds() {
        Object value = JsonParser.parse("\uFEFF{\"a\": [1, -2.5e1, \"x\\u0041\\n\"], \"b\": {\"c\": null}, \"d\": false}");
        Map<?, ?> map = (Map<?, ?>) value;
        List<?> list = (List<?>) map.get("a");
        assertEquals(new BigDecimal("1"), list.get(0));
        assertEquals(0, new BigDecimal("-25").compareTo((BigDecimal) list.get(1)));
        assertEquals("xA\n", list.get(2));
        assertNull(((Map<?, ?>) map.get("b")).get("c"));
        assertEquals(Boolean.FALSE, map.get("d"));
        assertThrows(IllegalArgumentException.class, () -> JsonParser.parse("[1, 2"));
        assertThrows(IllegalArgumentException.class, () -> JsonParser.parse("[1] x"));
        assertThrows(IllegalArgumentException.class, () -> JsonParser.parse("[\"abc]"));
    }
}
