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
 * Зберігання книг у JSON-файлі (input.json) — додаткове завдання.
 *
 * <p>Файл містить масив об'єктів; поле {@code type} визначає клас, решта полів — атрибути:</p>
 * <pre>
 * [
 *   {
 *     "type": "EBook",
 *     "title": "Clean Code",
 *     ...
 *     "fileFormat": "PDF",
 *     "fileSizeMb": 12.5
 *   }
 * ]
 * </pre>
 * <p>Рядки записуються в лапках, числа — без лапок, перерахування — назвою константи.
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
        ArrayList<Book> books = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        if (text.trim().isEmpty()) {
            return new LoadResult(books, errors);
        }
        Object root = JsonParser.parse(text);
        if (!(root instanceof List)) {
            throw new IllegalArgumentException("Помилка JSON: кореневий елемент має бути масивом [...]");
        }
        List<?> items = (List<?>) root;
        for (int i = 0; i < items.size(); i++) {
            try {
                books.add(BookFactory.create(toTextFields(items.get(i))));
            } catch (IllegalArgumentException e) {
                errors.add("Об'єкт №" + (i + 1) + ": " + e.getMessage() + " — об'єкт пропущено.");
            }
        }
        return new LoadResult(books, errors);
    }

    @Override
    public void save(List<Book> books) throws IOException {
        StringBuilder sb = new StringBuilder("[");
        String nl = System.lineSeparator();
        for (int i = 0; i < books.size(); i++) {
            sb.append(i == 0 ? nl : "," + nl).append("  {").append(nl);
            boolean first = true;
            for (Map.Entry<String, Object> field : books.get(i).toFieldMap().entrySet()) {
                if (!first) {
                    sb.append(',').append(nl);
                }
                Object value = field.getValue();
                sb.append("    ").append(JsonParser.quote(field.getKey())).append(": ")
                        .append(value instanceof Number ? value.toString() : JsonParser.quote(String.valueOf(value)));
                first = false;
            }
            sb.append(nl).append("  }");
        }
        sb.append(books.isEmpty() ? "]" : nl + "]").append(nl);
        BookStorage.writeSafely(path, sb.toString());
    }

    /**
     * Перетворює JSON-об'єкт на пари «назва поля — текстове значення» для {@link BookFactory}.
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
