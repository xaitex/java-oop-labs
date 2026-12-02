package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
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

    /** Підписи полів українською (назва поля - підпис) для меню, форм і повідомлень про помилки. */
    private static final Map<String, String> LABELS = new LinkedHashMap<>();

    static {
        LABELS.put("type", "Вид книги");
        LABELS.put("uuid", "UUID");
        LABELS.put("title", "Назва");
        LABELS.put("author", "Автор");
        LABELS.put("year", "Рік видання");
        LABELS.put("price", "Ціна, грн");
        LABELS.put("pages", "Сторінок");
        LABELS.put("genre", "Жанр");
        LABELS.put("fileFormat", "Формат файлу");
        LABELS.put("fileSizeMb", "Розмір файлу, МБ");
        LABELS.put("coverType", "Обкладинка");
        LABELS.put("weightGrams", "Вага, г");
        LABELS.put("narrator", "Диктор");
        LABELS.put("durationMinutes", "Тривалість, хв");
        LABELS.put("subject", "Предмет");
        LABELS.put("gradeLevel", "Клас (1-12)");
        LABELS.put("quantity", "Кількість примірників");
    }

    private BookFactory() {
    }

    /**
     * Повертає підпис поля українською.
     *
     * @param field назва поля (як у {@link Book#toFieldMap()})
     * @return підпис поля або сама назва, якщо підпису немає
     */
    public static String fieldLabel(String field) {
        String label = LABELS.get(field);
        return label == null ? field : label;
    }

    /**
     * Замінює в повідомленні технічні назви полів у лапках ('year') на підписи («Рік видання»).
     *
     * @param message повідомлення
     * @return повідомлення з підписами полів
     */
    public static String withLabels(String message) {
        String result = message;
        for (Map.Entry<String, String> entry : LABELS.entrySet()) {
            result = result.replace("'" + entry.getKey() + "'", "«" + entry.getValue() + "»");
        }
        return result;
    }

    /**
     * Повертає поля, які користувач може змінити для заданого виду книги
     * (усі поля, крім {@code type} і {@code uuid}).
     *
     * @param type назва класу книги
     * @return список назв полів
     * @throws IllegalArgumentException якщо вид книги невідомий
     */
    public static List<String> editableFields(String type) {
        List<String> names = fieldNames(type);
        names.remove("type");
        names.remove("uuid");
        return names;
    }

    /**
     * Створює копію книги, у якій змінено одне поле. Значення перевіряється так само, як під час
     * зчитування з файлу (числа, константи перерахувань, валідація в сетерах). Копія має той самий клас
     * і той самий UUID, а сама книга не змінюється. У дійсних числах дозволено кому замість крапки.
     *
     * @param book книга-оригінал (не null)
     * @param field назва поля, яке треба змінити (окрім {@code type} і {@code uuid})
     * @param value нове текстове значення (для перерахувань - назва константи, наприклад {@code FICTION})
     * @return нова книга зі зміненим полем
     * @throws IllegalArgumentException якщо поле не можна змінити або значення некоректне
     */
    public static Book withField(Book book, String field, String value) {
        if (book == null) {
            throw new IllegalArgumentException("Книга не може бути null");
        }
        String type = book.getClass().getSimpleName();
        if (!editableFields(type).contains(field)) {
            throw new IllegalArgumentException("Поле '" + field + "' не можна змінити для типу " + type);
        }
        Map<String, String> fields = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : book.toFieldMap().entrySet()) {
            fields.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        String newValue = value == null ? "" : value.trim();
        if (field.equals("price") || field.equals("fileSizeMb")) {
            newValue = newValue.replace(',', '.');
        }
        fields.put(field, newValue);
        return create(fields);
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
     * @throws InvalidFieldValueException якщо значення не є цілим числом
     */
    private static int parseInt(Map<String, String> fields, String name) {
        String value = require(fields, name).trim();
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new InvalidFieldValueException(name, value,
                    "Поле '" + name + "' має бути цілим числом, отримано '" + value + "'");
        }
    }

    /**
     * Перетворює значення поля на дійсне число (десятковий роздільник — крапка).
     *
     * @param fields поля об'єкта
     * @param name назва поля
     * @return дійсне число
     * @throws InvalidFieldValueException якщо значення не є числом
     */
    private static double parseDouble(Map<String, String> fields, String name) {
        String value = require(fields, name).trim();
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new InvalidFieldValueException(name, value,
                    "Поле '" + name + "' має бути числом, отримано '" + value + "'");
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
     * @throws InvalidFieldValueException якщо константи з такою назвою немає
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
            throw new InvalidFieldValueException(name, value, "Поле '" + name + "' має недопустиме значення '" + value
                    + "', допустимі: " + String.join(", ", allowed));
        }
    }
}
