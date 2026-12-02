package ua.edu.sumdu.j2se.pr4.gui;

import ua.edu.sumdu.j2se.pr4.Book;
import ua.edu.sumdu.j2se.pr4.BookFactory;
import ua.edu.sumdu.j2se.pr4.CoverType;
import ua.edu.sumdu.j2se.pr4.FileFormat;
import ua.edu.sumdu.j2se.pr4.Genre;
import ua.edu.sumdu.j2se.pr4.Library;
import ua.edu.sumdu.j2se.pr4.LibraryItem;
import ua.edu.sumdu.j2se.pr4.UuidParser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Логіка графічного інтерфейсу без залежності від JavaFX: додавання книги з полів форми,
 * короткий список колекції та пошук за UUID з повною інформацією про книгу.
 * Вікно {@link MainApp} лише відображає результати цих методів, тому логіку можна перевірити
 * звичайними автотестами JUnit.
 */
public class LibraryGuiModel {

    /** Види книг, які можна створити у формі (назви класів ієрархії). */
    public static final List<String> TYPES = Arrays.asList("EBook", "PaperBook", "AudioBook", "Textbook");

    /** Підписи полів форми та блоку повної інформації (назва поля - підпис українською). */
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
    }

    private final Library library;

    /**
     * Створює модель для заданої бібліотеки.
     *
     * @param library бібліотека (не null)
     * @throws IllegalArgumentException якщо library дорівнює null
     */
    public LibraryGuiModel(Library library) {
        if (library == null) {
            throw new IllegalArgumentException("Бібліотека не може бути null");
        }
        this.library = library;
    }

    /**
     * Повертає бібліотеку, з якою працює модель.
     *
     * @return бібліотека
     */
    public Library getLibrary() {
        return library;
    }

    /**
     * Повертає підпис поля українською.
     *
     * @param field назва поля (як у {@link Book#toFieldMap()})
     * @return підпис поля або сама назва, якщо підпису немає
     */
    public static String label(String field) {
        String label = LABELS.get(field);
        return label == null ? field : label;
    }

    /**
     * Повертає поля, які потрібно заповнити у формі для заданого виду книги
     * (усі поля, крім {@code type} і {@code uuid}: UUID створюється автоматично).
     *
     * @param type назва класу книги
     * @return список назв полів у порядку введення
     * @throws IllegalArgumentException якщо вид книги невідомий
     */
    public static List<String> formFields(String type) {
        List<String> fields = new ArrayList<>(BookFactory.fieldNames(type));
        fields.remove("type");
        fields.remove("uuid");
        return fields;
    }

    /**
     * Повертає короткий рядок для списку: вид, назва, автор, UUID і кількість примірників.
     *
     * @param item позиція фонду
     * @return короткий рядок
     */
    public static String shortLine(LibraryItem item) {
        return item.getBook().toShortString() + " | примірників: " + item.getQuantity();
    }

    /**
     * Повертає короткий список усіх книг бібліотеки (по одному рядку на позицію фонду).
     *
     * @return список коротких рядків з номерами
     */
    public List<String> shortList() {
        List<String> lines = new ArrayList<>();
        List<LibraryItem> items = library.getItems();
        for (int i = 0; i < items.size(); i++) {
            lines.add((i + 1) + ". " + shortLine(items.get(i)));
        }
        return lines;
    }

    /**
     * Створює книгу з полів форми та додає її до бібліотеки. UUID нова книга отримує автоматично.
     * Якщо така сама книга вже є, збільшується кількість її примірників (метод {@code addNewBook}).
     * У дійсних числах дозволено кому замість крапки.
     *
     * @param type     вид книги (назва класу)
     * @param values   значення полів форми (назва поля - текст)
     * @param quantity кількість примірників (текст)
     * @return позиція фонду з доданою книгою (нова або вже наявна)
     * @throws IllegalArgumentException якщо вид, поля або кількість некоректні; у повідомленні
     *                                  назви полів замінено підписами форми
     */
    public LibraryItem addBook(String type, Map<String, String> values, String quantity) {
        if (type == null || !TYPES.contains(type)) {
            throw new IllegalArgumentException("Оберіть вид книги: " + String.join(", ", TYPES));
        }
        int copies = parseQuantity(quantity);
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("type", type);
        for (String field : formFields(type)) {
            String value = values.get(field);
            if (value == null) {
                throw new IllegalArgumentException("Не заповнено поле «" + label(field) + "»");
            }
            value = value.trim();
            if (field.equals("price") || field.equals("fileSizeMb")) {
                value = value.replace(',', '.');
            }
            fields.put(field, value);
        }
        Book book;
        try {
            book = BookFactory.create(fields);
            library.addNewBook(book, copies);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(withLabels(e.getMessage()));
        }
        for (LibraryItem item : library.getItems()) {
            if (item.getBook().equals(book)) {
                return item;
            }
        }
        throw new IllegalStateException("Додану книгу не знайдено в бібліотеці");
    }

    /**
     * Шукає книгу за UUID, введеним у вигляді рядка.
     *
     * @param text текст UUID
     * @return знайдена позиція фонду або {@code null}, якщо книги з таким UUID немає
     * @throws IllegalArgumentException якщо UUID порожній або має некоректний формат
     */
    public LibraryItem findByUuid(String text) {
        return library.findByUuid(UuidParser.parse(text));
    }

    /**
     * Формує повну інформацію про книгу: вид, UUID, усі атрибути (з похідними класами)
     * та кількість примірників.
     *
     * @param item позиція фонду
     * @return багаторядковий текст
     */
    public static String details(LibraryItem item) {
        Book book = item.getBook();
        StringBuilder sb = new StringBuilder();
        sb.append(label("type")).append(": ").append(book.getType())
                .append(" (").append(book.getClass().getSimpleName()).append(")").append(System.lineSeparator());
        for (Map.Entry<String, Object> entry : book.toFieldMap().entrySet()) {
            if (entry.getKey().equals("type")) {
                continue;
            }
            sb.append(label(entry.getKey())).append(": ").append(display(entry.getKey(), entry.getValue()))
                    .append(System.lineSeparator());
        }
        sb.append("Примірників у бібліотеці: ").append(item.getQuantity());
        return sb.toString();
    }

    /**
     * Перетворює значення поля на зручний для читання текст (перерахування - українською назвою).
     *
     * @param field назва поля
     * @param value значення з {@link Book#toFieldMap()}
     * @return текст значення
     */
    private static String display(String field, Object value) {
        String text = String.valueOf(value);
        switch (field) {
            case "genre":
                return Genre.valueOf(text) + " (" + text + ")";
            case "coverType":
                return CoverType.valueOf(text) + " (" + text + ")";
            case "fileFormat":
                return FileFormat.valueOf(text).toString();
            default:
                return text;
        }
    }

    /**
     * Зчитує кількість примірників.
     *
     * @param text текст кількості
     * @return кількість
     * @throws IllegalArgumentException якщо текст не є цілим числом
     */
    private static int parseQuantity(String text) {
        String value = text == null ? "" : text.trim();
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Кількість примірників має бути цілим числом, отримано '" + value + "'");
        }
    }

    /**
     * Замінює в повідомленні про помилку технічні назви полів ('year') на підписи форми («Рік видання»).
     *
     * @param message повідомлення
     * @return повідомлення з підписами полів
     */
    private static String withLabels(String message) {
        String result = message;
        for (Map.Entry<String, String> entry : LABELS.entrySet()) {
            result = result.replace("'" + entry.getKey() + "'", "«" + entry.getValue() + "»");
        }
        return result;
    }
}
