package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Фабрика, що відновлює об'єкти ієрархії {@link Book} з текстових значень полів,
 * прочитаних із файлу. За полем {@code type} визначається клас, який треба створити.
 * Набір і порядок полів кожного типу збігається з {@link Book#toFieldMap()}.
 * Поле {@code uuid} необов'язкове: якщо воно є, книга отримує збережений UUID (ідентифікатор
 * не змінюється між запусками), інакше - новий випадковий UUID.
 */
public final class BookFactory {

    private static final List<String> BOOK_FIELDS =
            Arrays.asList("type", "uuid", "title", "author", "year", "price", "pages", "genre");

    private BookFactory() {
    }

    /**
     * Повертає перелік назв полів (у порядку запису) для заданого типу.
     *
     * @param type назва класу: Book, EBook, PaperBook, AudioBook або Textbook
     * @return список назв полів
     * @throws IllegalArgumentException якщо тип невідомий
     */
    public static List<String> fieldNames(String type) {
        List<String> names = new ArrayList<>(BOOK_FIELDS);
        switch (type) {
            case "Book":
                throw new IllegalArgumentException("Тип 'Book' - абстрактний клас, його об'єкт створити неможливо;"
                        + " вкажіть конкретний вид: EBook, PaperBook, AudioBook або Textbook");
            case "EBook":
                names.addAll(Arrays.asList("fileFormat", "fileSizeMb"));
                break;
            case "PaperBook":
                names.addAll(Arrays.asList("coverType", "weightGrams"));
                break;
            case "AudioBook":
                names.addAll(Arrays.asList("narrator", "durationMinutes"));
                break;
            case "Textbook":
                names.addAll(Arrays.asList("coverType", "weightGrams", "subject", "gradeLevel"));
                break;
            default:
                throw new IllegalArgumentException("Невідомий тип об'єкта: '" + type + "'");
        }
        return names;
    }

    /**
     * Створює об'єкт відповідного класу з текстових значень полів.
     * Значення перевіряються: відсутні поля, некоректні числа, невідомі константи
     * перерахувань та порушення обмежень класів (валідація в сетерах) призводять до винятку.
     *
     * @param fields пари «назва поля — текстове значення», серед яких обов'язково є {@code type}
     * @return створений об'єкт
     * @throws IllegalArgumentException якщо дані некоректні
     */
    public static Book create(Map<String, String> fields) {
        String type = require(fields, "type");
        for (String name : fields.keySet()) {
            if (!fieldNames(type).contains(name)) {
                throw new IllegalArgumentException("Невідоме поле '" + name + "' для типу " + type);
            }
        }
        String title = require(fields, "title");
        String author = require(fields, "author");
        int year = parseInt(fields, "year");
        double price = parseDouble(fields, "price");
        int pages = parseInt(fields, "pages");
        Genre genre = parseEnum(Genre.class, fields, "genre");

        Book book = createOfType(type, fields, title, author, year, price, pages, genre);
        String uuid = fields.get("uuid");
        if (uuid != null) {
            try {
                book.restoreUuid(UuidParser.parse(uuid));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Поле 'uuid': " + e.getMessage());
            }
        }
        return book;
    }

    /**
     * Створює об'єкт конкретного класу ієрархії за назвою типу.
     *
     * @param type назва класу
     * @param fields текстові поля книги (для полів похідного класу)
     * @param title назва
     * @param author автор
     * @param year рік видання
     * @param price ціна
     * @param pages кількість сторінок
     * @param genre жанр
     * @return створений об'єкт з новим UUID
     * @throws IllegalArgumentException якщо дані некоректні
     */
    private static Book createOfType(String type, Map<String, String> fields, String title, String author,
                                     int year, double price, int pages, Genre genre) {
        switch (type) {
            case "EBook":
                return new EBook(title, author, year, price, pages, genre,
                        parseEnum(FileFormat.class, fields, "fileFormat"), parseDouble(fields, "fileSizeMb"));
            case "PaperBook":
                return new PaperBook(title, author, year, price, pages, genre,
                        parseEnum(CoverType.class, fields, "coverType"), parseInt(fields, "weightGrams"));
            case "AudioBook":
                return new AudioBook(title, author, year, price, pages, genre,
                        require(fields, "narrator"), parseInt(fields, "durationMinutes"));
            default:
                return new Textbook(title, author, year, price, pages, genre,
                        parseEnum(CoverType.class, fields, "coverType"), parseInt(fields, "weightGrams"),
                        require(fields, "subject"), parseInt(fields, "gradeLevel"));
        }
    }

    /**
     * Повертає значення обов'язкового поля.
     *
     * @param fields поля об'єкта
     * @param name назва поля
     * @return значення поля
     * @throws IllegalArgumentException якщо поле відсутнє
     */
    private static String require(Map<String, String> fields, String name) {
        String value = fields.get(name);
        if (value == null) {
            throw new IllegalArgumentException("Відсутнє поле '" + name + "'");
        }
        return value;
    }

    /**
     * Перетворює значення поля на ціле число.
     *
     * @param fields поля об'єкта
     * @param name назва поля
     * @return ціле число
     * @throws IllegalArgumentException якщо значення не є цілим числом
     */
    private static int parseInt(Map<String, String> fields, String name) {
        String value = require(fields, name).trim();
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле '" + name + "' має бути цілим числом, отримано '" + value + "'");
        }
    }

    /**
     * Перетворює значення поля на дійсне число (десятковий роздільник — крапка).
     *
     * @param fields поля об'єкта
     * @param name назва поля
     * @return дійсне число
     * @throws IllegalArgumentException якщо значення не є числом
     */
    private static double parseDouble(Map<String, String> fields, String name) {
        String value = require(fields, name).trim();
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле '" + name + "' має бути числом, отримано '" + value + "'");
        }
    }

    /**
     * Перетворює значення поля на константу перерахування за її назвою (наприклад, {@code FICTION}).
     *
     * @param enumClass клас перерахування
     * @param fields поля об'єкта
     * @param name назва поля
     * @param <E> тип перерахування
     * @return константа перерахування
     * @throws IllegalArgumentException якщо константи з такою назвою немає
     */
    private static <E extends Enum<E>> E parseEnum(Class<E> enumClass, Map<String, String> fields, String name) {
        String value = require(fields, name).trim();
        try {
            return Enum.valueOf(enumClass, value);
        } catch (IllegalArgumentException e) {
            List<String> allowed = new ArrayList<>();
            for (E constant : enumClass.getEnumConstants()) {
                allowed.add(constant.name());
            }
            throw new IllegalArgumentException("Поле '" + name + "' має недопустиме значення '" + value
                    + "', допустимі: " + String.join(", ", allowed));
        }
    }
}
