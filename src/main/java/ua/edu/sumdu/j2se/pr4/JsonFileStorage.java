package ua.edu.sumdu.j2se.pr4;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Зберігання бібліотеки в JSON-файлі (input.json).
 *
 * <p>Кореневий об'єкт містить назву й адресу бібліотеки та масив книг; у кожній книзі поле {@code type}
 * визначає клас, поле {@code quantity} - кількість примірників, решта полів - атрибути книги:</p>
 * <pre>
 * {
 *   "name": "Наукова бібліотека СумДУ",
 *   "address": "м. Суми, вул. Римського-Корсакова, 2",
 *   "books": [
 *     {
 *       "type": "EBook",
 *       "quantity": 2,
 *       "title": "Clean Code",
 *       ...
 *     }
 *   ]
 * }
 * </pre>
 * <p>Рядки записуються в лапках, числа - без лапок, перерахування - назвою константи.
 * Для розбору використовується власний {@link JsonParser}, тому зовнішні бібліотеки не потрібні.</p>
 */
public class JsonFileStorage implements BookStorage {

    private final Path path;

    /**
     * Створює сховище для заданого файлу.
     *
     * @param path шлях до JSON-файлу
     */
    public JsonFileStorage(Path path) {
        this.path = path;
    }

    @Override
    public Path getPath() {
        return path;
    }

    @Override
    public LoadResult load() throws IOException {
        String text = Files.readString(path, StandardCharsets.UTF_8);
        Library library = Library.createDefault();
        List<String> errors = new ArrayList<>();
        if (text.trim().isEmpty()) {
            return new LoadResult(library, errors);
        }
        Object root = JsonParser.parse(text);
        if (!(root instanceof Map)) {
            throw new IllegalArgumentException("Помилка JSON: кореневий елемент має бути об'єктом {...}");
        }
        Map<?, ?> rootMap = (Map<?, ?>) root;
        Object books = rootMap.get("books");
        if (!(books instanceof List)) {
            throw new IllegalArgumentException("Помилка JSON: відсутній масив \"books\"");
        }
        for (Object key : rootMap.keySet()) {
            if (!key.equals("name") && !key.equals("address") && !key.equals("books")) {
                errors.add("Невідоме поле '" + key + "' у кореневому об'єкті - пропущено.");
            }
        }
        readLibraryField(rootMap, "name", library, errors);
        readLibraryField(rootMap, "address", library, errors);
        List<?> items = (List<?>) books;
        for (int i = 0; i < items.size(); i++) {
            try {
                Map<String, String> fields = toTextFields(items.get(i));
                int quantity = takeQuantity(fields);
                library.addNewBook(BookFactory.create(fields), quantity);
            } catch (IllegalArgumentException | LibraryException e) {
                errors.add("Книга №" + (i + 1) + ": " + e.getMessage() + " - книгу пропущено.");
            }
        }
        return new LoadResult(library, errors);
    }

    @Override
    public void save(Library library) throws IOException {
        String nl = System.lineSeparator();
        StringBuilder sb = new StringBuilder("{").append(nl);
        sb.append("  \"name\": ").append(JsonParser.quote(library.getName())).append(',').append(nl);
        sb.append("  \"address\": ").append(JsonParser.quote(library.getAddress())).append(',').append(nl);
        sb.append("  \"books\": [");
        List<LibraryItem> items = library.getItems();
        for (int i = 0; i < items.size(); i++) {
            sb.append(i == 0 ? nl : "," + nl).append("    {").append(nl);
            boolean first = true;
            for (Map.Entry<String, Object> field : items.get(i).getBook().toFieldMap().entrySet()) {
                if (!first) {
                    sb.append(',').append(nl);
                }
                appendField(sb, field.getKey(), field.getValue());
                if (first) {
                    sb.append(',').append(nl);
                    appendField(sb, "quantity", items.get(i).getQuantity());
                }
                first = false;
            }
            sb.append(nl).append("    }");
        }
        sb.append(items.isEmpty() ? "]" : nl + "  ]").append(nl).append('}').append(nl);
        BookStorage.writeSafely(path, sb.toString());
    }

    /**
     * Дописує одне поле книги у JSON: рядки в лапках, числа без лапок.
     *
     * @param sb буфер
     * @param key назва поля
     * @param value значення поля
     */
    private static void appendField(StringBuilder sb, String key, Object value) {
        sb.append("      ").append(JsonParser.quote(key)).append(": ")
                .append(value instanceof Number ? value.toString() : JsonParser.quote(String.valueOf(value)));
    }

    /**
     * Встановлює назву або адресу бібліотеки з кореневого об'єкта. Якщо поля немає,
     * залишається значення за замовчуванням; некоректне значення фіксується як помилка.
     *
     * @param root кореневий об'єкт
     * @param key {@code name} або {@code address}
     * @param library бібліотека
     * @param errors список помилок
     */
    private static void readLibraryField(Map<?, ?> root, String key, Library library, List<String> errors) {
        if (!root.containsKey(key)) {
            return;
        }
        Object value = root.get(key);
        try {
            if (!(value instanceof String)) {
                throw new IllegalArgumentException("поле має бути рядком");
            }
            if (key.equals("name")) {
                library.setName((String) value);
            } else {
                library.setAddress((String) value);
            }
        } catch (IllegalArgumentException e) {
            errors.add("Поле '" + key + "' бібліотеки: " + e.getMessage() + " - використано значення за замовчуванням.");
        }
    }

    /**
     * Вилучає з полів книги кількість примірників.
     *
     * @param fields текстові поля книги (поле {@code quantity} видаляється)
     * @return кількість примірників
     * @throws IllegalArgumentException якщо кількість відсутня або не є цілим числом
     */
    private static int takeQuantity(Map<String, String> fields) {
        String value = fields.remove("quantity");
        if (value == null) {
            throw new IllegalArgumentException("Відсутнє поле 'quantity'");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле 'quantity' має бути цілим числом, отримано '" + value + "'");
        }
    }

    /**
     * Перетворює JSON-об'єкт на пари «назва поля - текстове значення».
     *
     * @param item елемент масиву
     * @return текстові значення полів
     * @throws IllegalArgumentException якщо елемент не є об'єктом або містить значення недопустимого виду
     */
    private static Map<String, String> toTextFields(Object item) {
        if (!(item instanceof Map)) {
            throw new IllegalArgumentException("очікується JSON-об'єкт {...}");
        }
        Map<String, String> fields = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : ((Map<?, ?>) item).entrySet()) {
            Object value = entry.getValue();
            if (value instanceof String) {
                fields.put((String) entry.getKey(), (String) value);
            } else if (value instanceof BigDecimal) {
                fields.put((String) entry.getKey(), ((BigDecimal) value).toPlainString());
            } else {
                throw new IllegalArgumentException("поле '" + entry.getKey() + "' має бути рядком або числом");
            }
        }
        return fields;
    }
}
