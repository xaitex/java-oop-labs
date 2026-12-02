package ua.edu.sumdu.j2se.pr4;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Параметри підключення до бази даних, прочитані з конфігураційного файлу (db.properties).
 * Файл містить ключі {@code db.url}, {@code db.user} і {@code db.password}.
 *
 * @param url      JDBC-адреса бази даних
 * @param user     ім'я користувача
 * @param password пароль (може бути порожнім рядком)
 */
public record DatabaseConfig(String url, String user, String password) {

    /** Ключ адреси бази даних у файлі. */
    public static final String URL_KEY = "db.url";
    /** Ключ імені користувача у файлі. */
    public static final String USER_KEY = "db.user";
    /** Ключ пароля у файлі. */
    public static final String PASSWORD_KEY = "db.password";

    /**
     * Перевіряє параметри.
     *
     * @throws IllegalArgumentException якщо адреса чи користувач не задані або адреса не є JDBC-адресою
     */
    public DatabaseConfig {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("не задано параметр " + URL_KEY);
        }
        if (!url.startsWith("jdbc:")) {
            throw new IllegalArgumentException("параметр " + URL_KEY + " має починатися з 'jdbc:'");
        }
        if (user == null || user.isBlank()) {
            throw new IllegalArgumentException("не задано параметр " + USER_KEY);
        }
        if (password == null) {
            throw new IllegalArgumentException("не задано параметр " + PASSWORD_KEY);
        }
        url = url.trim();
        user = user.trim();
    }

    /**
     * Зчитує параметри підключення з файлу у форматі properties (кодування UTF-8).
     *
     * @param file шлях до конфігураційного файлу
     * @return параметри підключення
     * @throws IOException              якщо файл не вдалося прочитати
     * @throws IllegalArgumentException якщо у файлі бракує потрібних параметрів
     */
    public static DatabaseConfig load(Path file) throws IOException {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return new DatabaseConfig(properties.getProperty(URL_KEY), properties.getProperty(USER_KEY),
                properties.getProperty(PASSWORD_KEY));
    }

    /**
     * Повертає опис без пароля (пароль не виводиться в консоль).
     *
     * @return рядок з адресою та користувачем
     */
    @Override
    public String toString() {
        return "DatabaseConfig{url='" + url + "', user='" + user + "'}";
    }
}
