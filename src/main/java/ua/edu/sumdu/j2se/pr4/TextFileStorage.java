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
 * Зберігання бібліотеки в текстовому файлі (input.txt).
 *
 * <p>Формат: один запис на рядок, поля розділені символом {@code ;}. Рядок {@code Library} задає назву
 * та адресу бібліотеки, кожен інший рядок - книгу: першим іде тип (назва класу), другим - кількість
 * примірників, третім - UUID книги, далі атрибути книги:</p>
 * <pre>
 * Library;Наукова бібліотека СумДУ;м. Суми, вул. Римського-Корсакова, 2
 * PaperBook;3;6f1c2b9e-...;Кобзар;Тарас Шевченко;2020;350.0;720;FICTION;HARDCOVER;900
 * EBook;1;0d4a7c31-...;Clean Code;Robert Martin;2019;450.0;464;TECHNOLOGY;PDF;12.5
 * </pre>
 * <p>Рядки старого формату без UUID теж приймаються: книга отримує новий UUID, який буде записано
 * у файл під час наступного збереження.</p>
 * <p>Символи {@code ;} і {@code \} у значеннях екрануються як {@code \;} і {@code \\}.
 * Порожні рядки та рядки, що починаються з {@code #}, ігноруються. Файл читається й пишеться в UTF-8.
 * Якщо однакова книга трапляється у файлі кілька разів, кількості примірників додаються.</p>
 */
public class TextFileStorage implements BookStorage {

    /** Роздільник полів. */
    public static final char SEPARATOR = ';';
    /** Символ екранування. */
    public static final char ESCAPE = '\\';
    /** Тип рядка з даними бібліотеки. */
    public static final String LIBRARY_RECORD = "Library";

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
        Library library = Library.createDefault();
        boolean libraryRead = false;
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
                List<String> values = split(line);
                if (values.get(0).trim().equals(LIBRARY_RECORD)) {
                    if (libraryRead) {
                        throw new IllegalArgumentException("дані бібліотеки вже задано раніше");
                    }
                    readLibrary(values, library);
                    libraryRead = true;
                } else {
                    library.addNewBook(parseBook(values), parseQuantity(values));
                }
            } catch (IllegalArgumentException | LibraryException e) {
                errors.add("Рядок " + (i + 1) + ": " + e.getMessage() + " - рядок пропущено.");
            }
        }
        return new LoadResult(library, errors);
    }

    @Override
    public void save(Library library) throws IOException {
        String nl = System.lineSeparator();
        StringBuilder sb = new StringBuilder();
        sb.append("# Практична робота №16 - бібліотека. Один запис на рядок, поля через ';'.").append(nl);
        sb.append("# Library;назва;адреса").append(nl);
        sb.append("# Тип;кількість;uuid;назва;автор;рік;ціна;сторінки;жанр;... (Book - абстрактний, лише конкретні види)").append(nl);
        sb.append("# EBook;...;жанр;формат;розмір_МБ | PaperBook;...;жанр;обкладинка;вага_г").append(nl);
        sb.append("# AudioBook;...;жанр;диктор;тривалість_хв | Textbook;...;обкладинка;вага_г;предмет;клас").append(nl);
        sb.append(LIBRARY_RECORD).append(SEPARATOR).append(escape(library.getName()))
                .append(SEPARATOR).append(escape(library.getAddress())).append(nl);
        for (LibraryItem item : library.getItems()) {
            sb.append(formatItem(item)).append(nl);
        }
        BookStorage.writeSafely(path, sb.toString());
    }

    /**
     * Перетворює позицію фонду на рядок файлу: тип, кількість примірників, атрибути книги.
     *
     * @param item позиція фонду
     * @return рядок з полями, розділеними {@code ;}
     */
    static String formatItem(LibraryItem item) {
        StringBuilder sb = new StringBuilder();
        int index = 0;
        for (Object value : item.getBook().toFieldMap().values()) {
            if (index > 0) {
                sb.append(SEPARATOR);
            }
            sb.append(escape(String.valueOf(value)));
            if (index == 0) {
                sb.append(SEPARATOR).append(item.getQuantity());
            }
            index++;
        }
        return sb.toString();
    }

    /**
     * Встановлює назву й адресу бібліотеки з рядка {@code Library;назва;адреса}.
     *
     * @param values поля рядка
     * @param library бібліотека
     * @throws IllegalArgumentException якщо кількість полів неправильна або значення порожні
     */
    private static void readLibrary(List<String> values, Library library) {
        if (values.size() != 3) {
            throw new IllegalArgumentException("для запису Library очікується 3 поля, отримано " + values.size());
        }
        library.setName(values.get(1));
        library.setAddress(values.get(2));
    }

    /**
     * Зчитує кількість примірників (друге поле рядка книги).
     *
     * @param values поля рядка
     * @return кількість примірників
     * @throws IllegalArgumentException якщо значення не є цілим числом
     */
    private static int parseQuantity(List<String> values) {
        String value = values.get(1).trim();
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("кількість примірників має бути цілим числом, отримано '" + value + "'");
        }
    }

    /**
     * Створює книгу з полів рядка (без кількості примірників). Підтримуються рядки з UUID
     * (тип, кількість, uuid, атрибути) і рядки старого формату без UUID (тоді UUID генерується).
     *
     * @param values поля рядка: тип, кількість, [uuid,] атрибути книги
     * @return створена книга
     * @throws IllegalArgumentException якщо тип невідомий, кількість полів неправильна або дані некоректні
     */
    static Book parseBook(List<String> values) {
        String type = values.get(0).trim();
        List<String> names = BookFactory.fieldNames(type);
        if (values.size() == names.size()) {
            names.remove("uuid");
        } else if (values.size() != names.size() + 1) {
            throw new IllegalArgumentException("для типу " + type + " очікується " + (names.size() + 1)
                    + " полів (з кількістю примірників і UUID) або " + names.size()
                    + " (без UUID), отримано " + values.size());
        }
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("type", type);
        for (int i = 1; i < names.size(); i++) {
            fields.put(names.get(i), values.get(i + 1));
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
