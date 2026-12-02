package ua.edu.sumdu.j2se.pr4;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Зберігання книг у текстовому файлі (input.txt).
 *
 * <p>Формат: один об'єкт на рядок, поля розділені символом {@code ;}, першим іде тип (назва класу):</p>
 * <pre>
 * Book;Кобзар;Тарас Шевченко;2020;350.0;720;FICTION
 * EBook;Clean Code;Robert Martin;2019;450.0;464;TECHNOLOGY;PDF;12.5
 * </pre>
 * <p>Символи {@code ;} і {@code \} у значеннях екрануються як {@code \;} і {@code \\}.
 * Порожні рядки та рядки, що починаються з {@code #}, ігноруються. Файл читається й пишеться в UTF-8.</p>
 */
public class TextFileStorage implements BookStorage {

    /** Роздільник полів. */
    public static final char SEPARATOR = ';';
    /** Символ екранування. */
    public static final char ESCAPE = '\\';

    private final Path path;

    /**
     * Створює сховище для заданого файлу.
     *
     * @param path шлях до текстового файлу
     */
    public TextFileStorage(Path path) {
        this.path = path;
    }

    @Override
    public Path getPath() {
        return path;
    }

    @Override
    public LoadResult load() throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        ArrayList<Book> books = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (i == 0 && line.startsWith("﻿")) {
                line = line.substring(1);
            }
            if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                continue;
            }
            try {
                books.add(parseLine(line));
            } catch (IllegalArgumentException e) {
                errors.add("Рядок " + (i + 1) + ": " + e.getMessage() + " — рядок пропущено.");
            }
        }
        return new LoadResult(books, errors);
    }

    @Override
    public void save(List<Book> books) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# Практична робота №9 — колекція книг. Один об'єкт на рядок, поля через ';'.").append(System.lineSeparator());
        sb.append("# Book;назва;автор;рік;ціна;сторінки;жанр").append(System.lineSeparator());
        sb.append("# EBook;...;жанр;формат;розмір_МБ | PaperBook;...;жанр;обкладинка;вага_г").append(System.lineSeparator());
        sb.append("# AudioBook;...;жанр;диктор;тривалість_хв | Textbook;...;обкладинка;вага_г;предмет;клас").append(System.lineSeparator());
        for (Book book : books) {
            sb.append(formatLine(book)).append(System.lineSeparator());
        }
        BookStorage.writeSafely(path, sb.toString());
    }

    /**
     * Перетворює об'єкт на рядок файлу.
     *
     * @param book книга
     * @return рядок з полями, розділеними {@code ;}
     */
    static String formatLine(Book book) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Object value : book.toFieldMap().values()) {
            if (!first) {
                sb.append(SEPARATOR);
            }
            sb.append(escape(String.valueOf(value)));
            first = false;
        }
        return sb.toString();
    }

    /**
     * Розбирає рядок файлу та створює об'єкт відповідного класу.
     *
     * @param line рядок файлу
     * @return створений об'єкт
     * @throws IllegalArgumentException якщо рядок некоректний
     */
    static Book parseLine(String line) {
        List<String> values = split(line);
        String type = values.get(0).trim();
        List<String> names = BookFactory.fieldNames(type);
        if (values.size() != names.size()) {
            throw new IllegalArgumentException("для типу " + type + " очікується " + names.size()
                    + " полів, отримано " + values.size());
        }
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("type", type);
        for (int i = 1; i < names.size(); i++) {
            fields.put(names.get(i), values.get(i));
        }
        return BookFactory.create(fields);
    }

    /**
     * Екранує роздільник і символ екранування в значенні.
     *
     * @param value значення поля
     * @return екрановане значення
     */
    static String escape(String value) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == SEPARATOR || c == ESCAPE) {
                sb.append(ESCAPE);
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * Розбиває рядок на поля з урахуванням екранування.
     *
     * @param line рядок файлу
     * @return список значень полів
     * @throws IllegalArgumentException якщо рядок закінчується незавершеною послідовністю екранування
     */
    static List<String> split(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == ESCAPE) {
                if (i + 1 >= line.length()) {
                    throw new IllegalArgumentException("рядок закінчується символом екранування '\\'");
                }
                i++;
                current.append(line.charAt(i));
            } else if (c == SEPARATOR) {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString());
        return parts;
    }
}
