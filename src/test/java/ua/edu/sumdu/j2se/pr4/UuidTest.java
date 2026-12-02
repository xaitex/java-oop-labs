package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для UUID книг: інтерфейс {@link Identifiable}, автоматичне створення UUID,
 * розбір рядка ({@link UuidParser}), пошук за UUID і збереження UUID у файлах.
 */
class UuidTest {

    @TempDir
    Path dir;

    private static Book kobzar() {
        return new PaperBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION, CoverType.HARDCOVER, 900);
    }

    @Test
    void everyBookClassShouldBeIdentifiable() {
        assertTrue(Identifiable.class.isAssignableFrom(Book.class));
        assertTrue(Identifiable.class.isAssignableFrom(LibraryItem.class));
        for (Book book : BookFactoryTest.allTypes()) {
            assertInstanceOf(Identifiable.class, book);
            assertNotNull(book.getUuid());
        }
    }

    @Test
    void uuidShouldBeCreatedAutomaticallyUniqueAndStable() {
        Set<UUID> ids = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            ids.add(kobzar().getUuid());
        }
        assertEquals(1000, ids.size());
        Book book = kobzar();
        UUID first = book.getUuid();
        book.setPrice(999.0);
        book.setTitle("Кобзар (нове видання)");
        assertEquals(first, book.getUuid());
        assertEquals(4, first.version(), "UUID.randomUUID() створює UUID версії 4");
    }

    @Test
    void equalBooksShouldHaveDifferentUuidButStayEqual() {
        Book a = kobzar();
        Book b = kobzar();
        assertNotEquals(a.getUuid(), b.getUuid());
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void toStringAndShortStringShouldShowUuid() {
        Book book = kobzar();
        assertTrue(book.toString().startsWith("PaperBook{uuid=" + book.getUuid() + ", title='Кобзар'"));
        assertTrue(book.toString().endsWith("cover=Тверда, weight=900 г}"));
        assertEquals("PaperBook: Кобзар (Тарас Шевченко) | UUID: " + book.getUuid(), book.toShortString());
        assertFalse(book.toShortString().contains("350"));
        Book textbook = BookFactoryTest.allTypes().get(4);
        assertTrue(textbook.toShortString().startsWith("Textbook: Алгебра (Олександр Істер) | UUID: "));
    }

    @Test
    void parserShouldAcceptValidUuid() {
        UUID uuid = UUID.randomUUID();
        assertEquals(uuid, UuidParser.parse(uuid.toString()));
        assertEquals(uuid, UuidParser.parse("  " + uuid.toString().toUpperCase() + "  "));
        assertEquals(new UUID(0, 0), UuidParser.parse("00000000-0000-0000-0000-000000000000"));
    }

    @Test
    void parserShouldRejectInvalidFormat() {
        String[] invalid = {null, "", "   ", "abc", "1-2-3-4-5", "123e4567-e89b-12d3-a456-42661417400",
            "123e4567-e89b-12d3-a456-4266141740000", "123e4567e89b12d3a456426614174000",
            "g23e4567-e89b-12d3-a456-426614174000", "123e4567-e89b-12d3-a456_426614174000"};
        for (String text : invalid) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> UuidParser.parse(text));
            assertTrue(e.getMessage().contains("UUID"), e.getMessage());
        }
        assertDoesNotThrow(() -> UUID.fromString("1-2-3-4-5"), "звичайний fromString такий рядок пропускає");
    }

    @Test
    void libraryShouldFindBookByUuid() {
        Library library = TextFileStorageTest.sampleLibrary();
        for (LibraryItem item : library.getItems()) {
            assertSame(item, library.findByUuid(item.getBook().getUuid()));
            assertEquals(item.getBook().getUuid(), item.getUuid());
        }
        assertNull(library.findByUuid(UUID.randomUUID()));
        assertNull(new Library("Порожня", "Суми").findByUuid(UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class, () -> library.findByUuid(null));
    }

    @Test
    void genericSearchShouldWorkForAnyIdentifiableList() {
        List<Book> books = new ArrayList<>(BookFactoryTest.allTypes());
        Book target = books.get(3);
        assertSame(target, Identifiable.findByUuid(books, target.getUuid()));
        assertNull(Identifiable.findByUuid(books, UUID.randomUUID()));
        assertNull(Identifiable.findByUuid(new ArrayList<Book>(), target.getUuid()));
    }

    @Test
    void libraryShouldRejectAnotherBookWithUsedUuidAndMergeEqualBooks() {
        Library library = new Library("Бібліотека", "Суми");
        Book first = kobzar();
        library.addNewBook(first, 1);
        Book same = kobzar();
        assertEquals(3, library.addNewBook(same, 2));
        assertEquals(first.getUuid(), library.getItems().get(0).getUuid());
        Book other = BookFactoryTest.allTypes().get(1);
        other.restoreUuid(first.getUuid());
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> library.addNewBook(other, 1));
        assertTrue(e.getMessage().contains(first.getUuid().toString()));
        assertEquals(1, library.size());
    }

    @Test
    void textFileShouldKeepUuidBetweenRuns() throws IOException {
        TextFileStorage storage = new TextFileStorage(dir.resolve("input.txt"));
        Library library = TextFileStorageTest.sampleLibrary();
        storage.save(library);
        Library loaded = storage.load().library();
        for (int i = 0; i < library.size(); i++) {
            assertEquals(library.getItems().get(i).getUuid(), loaded.getItems().get(i).getUuid());
        }
    }

    @Test
    void jsonFileShouldKeepUuidBetweenRuns() throws IOException {
        Path file = dir.resolve("input.json");
        JsonFileStorage storage = new JsonFileStorage(file);
        Library library = TextFileStorageTest.sampleLibrary();
        storage.save(library);
        assertTrue(Files.readString(file, StandardCharsets.UTF_8)
                .contains("\"uuid\": \"" + library.getItems().get(0).getUuid() + "\""));
        Library loaded = storage.load().library();
        for (int i = 0; i < library.size(); i++) {
            assertEquals(library.getItems().get(i).getUuid(), loaded.getItems().get(i).getUuid());
        }
    }

    @Test
    void oldLinesWithoutUuidShouldGetNewUuidAndBadUuidShouldBeReported() throws IOException {
        Path file = dir.resolve("input.txt");
        String kept = "0d4a7c31-5b7e-4c2a-9f1e-3a2b1c0d9e8f";
        Files.writeString(file, String.join("\n",
                "Library;Бібліотека;Суми",
                "PaperBook;3;Кобзар;Тарас Шевченко;2020;350.0;720;FICTION;HARDCOVER;900",
                "EBook;1;" + kept + ";Clean Code;Robert Martin;2019;450.0;464;TECHNOLOGY;PDF;12.5",
                "EBook;1;not-a-uuid;A;B;2019;1.0;1;OTHER;PDF;1.0",
                "AudioBook;2;" + kept + ";Інститут;Стівен Кінг;2019;399.0;576;FANTASY;Олексій Богданович;1145"),
                StandardCharsets.UTF_8);
        LoadResult result = new TextFileStorage(file).load();
        Library library = result.library();
        assertEquals(2, library.size());
        assertNotNull(library.getItems().get(0).getUuid());
        assertEquals(UUID.fromString(kept), library.getItems().get(1).getUuid());
        assertEquals(2, result.errors().size());
        assertTrue(result.errors().get(0).startsWith("Рядок 4:") && result.errors().get(0).contains("uuid"));
        assertTrue(result.errors().get(1).startsWith("Рядок 5:") && result.errors().get(1).contains("вже є"));
    }
}
