package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для JSON-сховища бібліотеки (input.json) та розбирача JsonParser.
 */
class JsonFileStorageTest {

    @TempDir
    Path dir;

    private static final String KOBZAR = "{\"type\":\"PaperBook\",\"quantity\":3,\"title\":\"Кобзар\","
            + "\"author\":\"Тарас Шевченко\",\"year\":2020,\"price\":350.0,\"pages\":720,\"genre\":\"FICTION\","
            + "\"coverType\":\"HARDCOVER\",\"weightGrams\":900}";

    @Test
    void saveThenLoadShouldRestoreLibraryWithQuantities() throws IOException {
        JsonFileStorage storage = new JsonFileStorage(dir.resolve("input.json"));
        Library library = TextFileStorageTest.sampleLibrary();
        storage.save(library);
        LoadResult result = storage.load();
        assertFalse(result.hasErrors());
        TextFileStorageTest.assertSameLibrary(library, result.library());
    }

    @Test
    void savedJsonShouldContainLibraryTypeAndQuantity() throws IOException {
        Path file = dir.resolve("input.json");
        JsonFileStorage storage = new JsonFileStorage(file);
        storage.save(TextFileStorageTest.sampleLibrary());
        String json = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(json.contains("\"name\": \"Наукова бібліотека СумДУ\""));
        assertTrue(json.contains("\"type\": \"Textbook\""));
        assertTrue(json.contains("\"quantity\": 5"));
        assertTrue(json.contains("\"fileSizeMb\": 12.5"));
        storage.save(storage.load().library());
        assertEquals(json, Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void shouldHandleSpecialCharactersAndEmptyLibrary() throws IOException {
        JsonFileStorage storage = new JsonFileStorage(dir.resolve("input.json"));
        Library library = new Library("Бібліотека \"Читай\"", "C:\\Суми");
        library.addNewBook(new PaperBook("Say \"Hi\" \\ path", "Автор/Author", 2000, 10.0, 10, Genre.OTHER,
                CoverType.PAPERBACK, 100), 1);
        storage.save(library);
        TextFileStorageTest.assertSameLibrary(library, storage.load().library());
        Library empty = new Library("Порожня", "Суми");
        storage.save(empty);
        TextFileStorageTest.assertSameLibrary(empty, storage.load().library());
    }

    @Test
    void duplicateBooksShouldBeMergedByAddNewBook() throws IOException {
        Path file = dir.resolve("input.json");
        Files.writeString(file, "{\"name\":\"Б\",\"address\":\"С\",\"books\":[" + KOBZAR + "," + KOBZAR + "]}",
                StandardCharsets.UTF_8);
        LoadResult result = new JsonFileStorage(file).load();
        assertEquals(1, result.library().size());
        assertEquals(6, result.library().getTotalCopies());
    }

    @Test
    void shouldSkipInvalidBooksAndKeepValidOnes() throws IOException {
        Path file = dir.resolve("input.json");
        Files.writeString(file, "{\n"
                + "\"name\": \"Бібліотека СумДУ\",\n"
                + "\"address\": 42,\n"
                + "\"city\": \"Суми\",\n"
                + "\"books\": [\n"
                + KOBZAR + ",\n"
                + "{\"type\":\"Comics\",\"quantity\":1,\"title\":\"X\"},\n"
                + "{\"type\":\"PaperBook\",\"title\":\"A\",\"author\":\"B\",\"year\":2000,\"price\":1,\"pages\":1,\"genre\":\"OTHER\",\"coverType\":\"PAPERBACK\",\"weightGrams\":100},\n"
                + "{\"type\":\"PaperBook\",\"quantity\":1.5,\"title\":\"A\",\"author\":\"B\",\"year\":2000,\"price\":1,"
                + "\"pages\":1,\"genre\":\"OTHER\",\"coverType\":\"PAPERBACK\",\"weightGrams\":100},\n"
                + "{\"type\":\"PaperBook\",\"quantity\":-2,\"title\":\"A\",\"author\":\"B\",\"year\":2000,\"price\":1,"
                + "\"pages\":1,\"genre\":\"OTHER\",\"coverType\":\"PAPERBACK\",\"weightGrams\":100},\n"
                + "42,\n"
                + "{\"type\":\"Book\",\"quantity\":1,\"title\":\"A\",\"author\":\"B\",\"year\":2000,\"price\":1,"
                + "\"pages\":1,\"genre\":\"OTHER\"},\n"
                + "{\"type\":\"Textbook\",\"quantity\":2,\"title\":\"Алгебра\",\"author\":\"Істер\",\"year\":2022,"
                + "\"price\":260,\"pages\":256,\"genre\":\"SCIENCE\",\"coverType\":\"HARDCOVER\",\"weightGrams\":450,"
                + "\"subject\":\"Математика\",\"gradeLevel\":8}\n"
                + "]}", StandardCharsets.UTF_8);
        LoadResult result = new JsonFileStorage(file).load();
        Library library = result.library();
        assertEquals("Бібліотека СумДУ", library.getName());
        assertEquals(Library.DEFAULT_ADDRESS, library.getAddress());
        assertEquals(2, library.size());
        assertInstanceOf(Textbook.class, library.getItems().get(1).getBook());
        List<String> errors = result.errors();
        assertEquals(8, errors.size());
        assertTrue(errors.get(0).contains("city"));
        assertTrue(errors.get(1).contains("address"));
        assertTrue(errors.get(2).startsWith("Книга №2:") && errors.get(2).contains("Comics"));
        assertTrue(errors.get(3).contains("Відсутнє поле 'quantity'"));
        assertTrue(errors.get(4).contains("1.5"));
        assertTrue(errors.get(5).contains("більшою за 0"));
        assertTrue(errors.get(6).contains("JSON-об'єкт"));
        assertTrue(errors.get(7).startsWith("Книга №7:") && errors.get(7).contains("абстрактний клас"));
    }

    @Test
    void brokenJsonShouldThrowWithPosition() throws IOException {
        Path file = dir.resolve("input.json");
        Files.writeString(file, "{\n  \"name\": \"Б\",\n  \"books\" []\n}", StandardCharsets.UTF_8);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                new Executable() {
                    @Override
                    public void execute() throws Throwable {
                        new JsonFileStorage(file).load();
                    }
                });
        assertTrue(e.getMessage().contains("рядок 3"));
        Files.writeString(file, "[" + KOBZAR + "]", StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new JsonFileStorage(file).load();
            }
        });
        Files.writeString(file, "{\"name\": \"Б\"}", StandardCharsets.UTF_8);
        assertTrue(assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new JsonFileStorage(file).load();
            }
        }).getMessage().contains("books"));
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
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                JsonParser.parse("[1, 2");
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                JsonParser.parse("[1] x");
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                JsonParser.parse("[\"abc]");
            }
        });
    }
}
