package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для текстового сховища (input.txt).
 */
class TextFileStorageTest {

    @TempDir
    Path dir;

    @Test
    void saveThenLoadShouldRestoreAllTypes() throws IOException {
        TextFileStorage storage = new TextFileStorage(dir.resolve("input.txt"));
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
    void savedFileShouldBeStableAfterSecondRoundTrip() throws IOException {
        Path file = dir.resolve("input.txt");
        TextFileStorage storage = new TextFileStorage(file);
        storage.save(BookFactoryTest.allTypes());
        String first = Files.readString(file, StandardCharsets.UTF_8);
        storage.save(storage.load().books());
        assertEquals(first, Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void shouldEscapeSeparatorAndBackslash() throws IOException {
        TextFileStorage storage = new TextFileStorage(dir.resolve("input.txt"));
        List<Book> books = new ArrayList<>();
        books.add(new Book("Java; Part \\ 1", "A;B", 2000, 10.0, 10, Genre.OTHER));
        storage.save(books);
        assertEquals(books, storage.load().books());
        assertEquals("Book;Java\\; Part \\\\ 1;A\\;B;2000;10.0;10;OTHER", TextFileStorage.formatLine(books.get(0)));
    }

    @Test
    void shouldSkipInvalidLinesAndKeepValidOnes() throws IOException {
        Path file = dir.resolve("input.txt");
        Files.writeString(file, String.join("\n",
                "﻿# коментар",
                "",
                "Book;Кобзар;Тарас Шевченко;2020;350.0;720;FICTION",
                "Magazine;X;Y;2020;1.0;1;OTHER",
                "EBook;A;B;2019;abc;100;SCIENCE;PDF;1.0",
                "PaperBook;A;B;2019;10.0;100;HISTORY;HARDCOVER",
                "Textbook;A;B;2019;10.0;100;SCIENCE;SOFT;100;Фізика;7",
                "AudioBook;A;B;2019;10.0;100;FANTASY;Диктор;0",
                "AudioBook;Інститут;Стівен Кінг;2019;399.0;576;FANTASY;Олексій Богданович;1145",
                "Book;A;B;2000;1.0;1;OTHER\\"), StandardCharsets.UTF_8);
        LoadResult result = new TextFileStorage(file).load();
        assertEquals(2, result.books().size());
        assertInstanceOf(AudioBook.class, result.books().get(1));
        assertEquals(6, result.errors().size());
        assertTrue(result.errors().get(0).startsWith("Рядок 4:"));
        assertTrue(result.errors().get(0).contains("Magazine"));
        assertTrue(result.errors().get(1).contains("price"));
        assertTrue(result.errors().get(2).contains("очікується 9 полів, отримано 8"));
        assertTrue(result.errors().get(3).contains("HARDCOVER, PAPERBACK"));
        assertTrue(result.errors().get(4).contains("Тривалість"));
    }

    @Test
    void emptyFileShouldGiveEmptyCollection() throws IOException {
        Path file = dir.resolve("input.txt");
        Files.writeString(file, "", StandardCharsets.UTF_8);
        LoadResult result = new TextFileStorage(file).load();
        assertTrue(result.books().isEmpty());
        assertFalse(result.hasErrors());
    }

    @Test
    void missingFileShouldThrow() {
        assertThrows(NoSuchFileException.class, () -> new TextFileStorage(dir.resolve("none.txt")).load());
    }
}
