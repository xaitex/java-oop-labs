package ua.edu.sumdu.j2se.pr4;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Клас для роботи з базою даних через JDBC: зберігає книги всіх видів в одній таблиці {@code books}.
 * Конкретний клас об'єкта записується в поле-дискримінатор {@code type}, а поля, яких немає в цьому
 * класі, отримують значення NULL. Усі запити виконуються через {@link PreparedStatement}
 * з параметрами, значення в текст SQL не підставляються.
 */
public class BookRepository implements AutoCloseable {

    /** Назви стовпців таблиці (крім id і created_at) у порядку параметрів INSERT. */
    static final List<String> COLUMNS = Collections.unmodifiableList(Arrays.asList(
            "type", "title", "author", "year", "price", "pages", "genre", "quantity",
            "file_format", "file_size_mb", "cover_type", "weight_grams",
            "narrator", "duration_minutes", "subject", "grade_level"));

    private static final String INSERT_SQL = "INSERT INTO books (type, title, author, year, price, pages, genre, "
            + "quantity, file_format, file_size_mb, cover_type, weight_grams, narrator, duration_minutes, "
            + "subject, grade_level) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String COUNT_SQL = "SELECT COUNT(*) FROM books";

    /** SQL-типи стовпців (для setNull) у тому самому порядку, що й {@link #COLUMNS}. */
    private static final int[] SQL_TYPES = {
        Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.INTEGER, Types.DECIMAL, Types.INTEGER, Types.VARCHAR,
        Types.INTEGER, Types.VARCHAR, Types.DOUBLE, Types.VARCHAR, Types.INTEGER,
        Types.VARCHAR, Types.INTEGER, Types.VARCHAR, Types.INTEGER
    };

    private final Connection connection;

    /**
     * Відкриває підключення до бази даних і перевіряє, що таблиця {@code books} існує.
     *
     * @param config параметри підключення (не null)
     * @throws SQLException якщо підключитися не вдалося або таблиці немає
     */
    public BookRepository(DatabaseConfig config) throws SQLException {
        if (config == null) {
            throw new IllegalArgumentException("Параметри підключення не задано");
        }
        connection = DriverManager.getConnection(config.url(), config.user(), config.password());
        try {
            count();
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
    }

    /**
     * Перетворює книгу на значення стовпців таблиці: спільні поля з {@link Book#toFieldMap()},
     * поля підкласів або їхнє значення, або null, якщо в цьому класі такого поля немає.
     *
     * @param book     книга (не null)
     * @param quantity кількість примірників (більша за 0)
     * @return значення для кожного стовпця з {@link #COLUMNS}
     * @throws IllegalArgumentException якщо аргументи некоректні
     */
    static Map<String, Object> toColumnValues(Book book, int quantity) {
        if (book == null) {
            throw new IllegalArgumentException("Книга не може бути null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Кількість примірників має бути більшою за 0");
        }
        Map<String, Object> fields = book.toFieldMap();
        Map<String, Object> values = new LinkedHashMap<>();
        for (String column : COLUMNS) {
            values.put(column, fields.get(toFieldName(column)));
        }
        values.put("price", BigDecimal.valueOf(book.getPrice()));
        values.put("quantity", quantity);
        return values;
    }

    /**
     * Перетворює назву стовпця (snake_case) на назву поля класу (camelCase): file_size_mb -> fileSizeMb.
     *
     * @param column назва стовпця
     * @return назва поля
     */
    static String toFieldName(String column) {
        StringBuilder name = new StringBuilder();
        boolean upper = false;
        for (char c : column.toCharArray()) {
            if (c == '_') {
                upper = true;
            } else {
                name.append(upper ? Character.toUpperCase(c) : c);
                upper = false;
            }
        }
        return name.toString();
    }

    /**
     * Додає запис про книгу в таблицю (INSERT через PreparedStatement).
     *
     * @param book     книга
     * @param quantity кількість примірників, яку додано до бібліотеки
     * @return згенерований базою даних id нового запису
     * @throws SQLException якщо запит не вдалося виконати
     */
    public long insert(Book book, int quantity) throws SQLException {
        Map<String, Object> values = toColumnValues(book, quantity);
        try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL,
                Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < COLUMNS.size(); i++) {
                Object value = values.get(COLUMNS.get(i));
                if (value == null) {
                    statement.setNull(i + 1, SQL_TYPES[i]);
                } else {
                    statement.setObject(i + 1, value);
                }
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("База даних не повернула id нового запису");
    }

    /**
     * Повертає кількість записів у таблиці.
     *
     * @return кількість записів
     * @throws SQLException якщо запит не вдалося виконати
     */
    public int count() throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(COUNT_SQL);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    /**
     * Закриває підключення до бази даних.
     *
     * @throws SQLException якщо під час закриття сталася помилка
     */
    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
