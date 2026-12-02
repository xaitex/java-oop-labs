package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для текстового сховища бібліотеки (input.txt).
 */
class TextFileStorageTest {

    @TempDir
    Path dir;

    static Library sampleLibrary() {
        Library library = new Library("Наукова бібліотека СумДУ", "м. Суми, вул. Римського-Корсакова, 2");
        int quantity = 1;
        for (Book book : BookFactoryTest.allTypes()) {
            library.addNewBook(book, quantity++);
        }
        return library;
    }

    static void assertSameLibrary(Library expected, Library actual) {
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getAddress(), actual.getAddress());
        assertEquals(expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            LibraryItem e = expected.getItems().get(i);
            LibraryItem a = actual.getItems().get(i);
            assertEquals(e.getBook().getClass(), a.getBook().getClass());
            assertEquals(e.getBook(), a.getBook());
            assertEquals(e.getQuantity(), a.getQuantity());
        }
    }

    @Test
    void saveThenLoadShouldRestoreLibraryWithQuantities() throws IOException {
        TextFileStorage storage = new TextFileStorage(dir.resolve("input.txt"));
        Library library = sampleLibrary();
        storage.save(library);
        LoadResult result = storage.load();
        assertFalse(result.hasErrors());
        assertSameLibrary(library, result.library());
        assertEquals(15, result.library().getTotalCopies());
    }

    @Test
    void savedFileShouldBeStableAfterSecondRoundTrip() throws IOException {
        Path file = dir.resolve("input.txt");
        TextFileStorage storage = new TextFileStorage(file);
        storage.save(sampleLibrary());
        String first = Files.readString(file, StandardCharsets.UTF_8);
        storage.save(storage.load().library());
        assertEquals(first, Files.readString(file, StandardCharsets.UTF_8));
        assertTrue(first.contains("Library;Наукова бібліотека СумДУ;м. Суми, вул. Римського-Корсакова, 2"));
        Book algebra = storage.load().library().getItems().get(4).getBook();
        assertTrue(first.contains("Textbook;5;" + algebra.getUuid() + ";Алгебра;"));
    }

    @Test
    void shouldEscapeSeparatorAndBackslash() throws IOException {
        TextFileStorage storage = new TextFileStorage(dir.resolve("input.txt"));
        Library library = new Library("Бібліотека; філія \\ 1", "Суми");
        library.addNewBook(new PaperBook("Java; Part \\ 1", "A;B", 2000, 10.0, 10, Genre.OTHER,
                CoverType.PAPERBACK, 100), 2);
        storage.save(library);
        assertSameLibrary(library, storage.load().library());
        Book book = library.getItems().get(0).getBook();
        assertEquals("PaperBook;2;" + book.getUuid() + ";Java\\; Part \\\\ 1;A\\;B;2000;10.0;10;OTHER;PAPERBACK;100",
                TextFileStorage.formatItem(library.getItems().get(0)));
    }

    @Test
    void duplicateBooksInFileShouldBeMergedByAddNewBook() throws IOException {
        Path file = dir.resolve("input.txt");
        Files.writeString(file, String.join("\n",
                "Library;Бібліотека;Суми",
                "PaperBook;3;Кобзар;Тарас Шевченко;2020;350.0;720;FICTION;HARDCOVER;900",
                "EBook;1;Clean Code;Robert Martin;2019;450.0;464;TECHNOLOGY;PDF;12.5",
                "PaperBook;2;Кобзар;Тарас Шевченко;2020;350.0;720;FICTION;HARDCOVER;900"), StandardCharsets.UTF_8);
        LoadResult result = new TextFileStorage(file).load();
        assertFalse(result.hasErrors());
        assertEquals(2, result.library().size());
        assertEquals(5, result.library().getItems().get(0).getQuantity());
        assertEquals(6, result.library().getTotalCopies());
    }

    @Test
    void shouldSkipInvalidLinesAndKeepValidOnes() throws IOException {
        Path file = dir.resolve("input.txt");
        Files.writeString(file, String.join("\n",
                "﻿# коментар",
                "Library;Бібліотека СумДУ;Суми",
                "PaperBook;3;Кобзар;Тарас Шевченко;2020;350.0;720;FICTION;HARDCOVER;900",
                "Magazine;1;X;Y;2020;1.0;1;OTHER",
                "PaperBook;три;A;B;2000;1.0;1;OTHER;PAPERBACK;100",
                "PaperBook;0;A;B;2000;1.0;1;OTHER;PAPERBACK;100",
                "PaperBook;A;B;2000;1.0;1;OTHER;PAPERBACK;100",
                "EBook;1;A;B;2019;abc;100;SCIENCE;PDF;1.0",
                "Library;Інша;Київ",
                "AudioBook;2;Інститут;Стівен Кінг;2019;399.0;576;FANTASY;Олексій Богданович;1145",
                "PaperBook;1;A;B;2000;1.0;1;OTHER;PAPERBACK;100\\",
                "Book;1;A;B;2000;1.0;1;OTHER"), StandardCharsets.UTF_8);
        LoadResult result = new TextFileStorage(file).load();
        Library library = result.library();
        assertEquals("Бібліотека СумДУ", library.getName());
        assertEquals(2, library.size());
        assertEquals(5, library.getTotalCopies());
        List<String> errors = result.errors();
        assertEquals(8, errors.size());
        assertTrue(errors.get(0).startsWith("Рядок 4:") && errors.get(0).contains("Magazine"));
        assertTrue(errors.get(1).contains("кількість примірників має бути цілим числом"));
        assertTrue(errors.get(2).contains("більшою за 0"));
        assertTrue(errors.get(3).contains("очікується 11 полів (з кількістю примірників і UUID) або 10 (без UUID)"));
        assertTrue(errors.get(4).contains("price"));
        assertTrue(errors.get(5).contains("дані бібліотеки вже задано"));
        assertTrue(errors.get(6).startsWith("Рядок 11:"));
        assertTrue(errors.get(7).startsWith("Рядок 12:") && errors.get(7).contains("абстрактний клас"));
    }

    @Test
    void fileWithoutLibraryRecordShouldUseDefaults() throws IOException {
        Path file = dir.resolve("input.txt");
        Files.writeString(file, "PaperBook;1;Кобзар;Тарас Шевченко;2020;350.0;720;FICTION;HARDCOVER;900\nLibrary;;Суми\n",
                StandardCharsets.UTF_8);
        LoadResult result = new TextFileStorage(file).load();
        assertEquals(Library.DEFAULT_NAME, result.library().getName());
        assertEquals(Library.DEFAULT_ADDRESS, result.library().getAddress());
        assertEquals(1, result.library().size());
        assertEquals(1, result.errors().size());
    }

    @Test
    void emptyFileShouldGiveEmptyLibrary() throws IOException {
        Path file = dir.resolve("input.txt");
        Files.writeString(file, "", StandardCharsets.UTF_8);
        LoadResult result = new TextFileStorage(file).load();
        assertTrue(result.library().isEmpty());
        assertFalse(result.hasErrors());
    }

    @Test
    void missingFileShouldThrow() {
        assertThrows(NoSuchFileException.class, () -> new TextFileStorage(dir.resolve("none.txt")).load());
    }
}
