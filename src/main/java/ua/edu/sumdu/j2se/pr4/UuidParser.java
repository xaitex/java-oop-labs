package ua.edu.sumdu.j2se.pr4;

import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Перетворення рядка, введеного користувачем або прочитаного з файлу, на {@link UUID}.
 * <p>
 * Стандартний {@link UUID#fromString(String)} приймає і неповні рядки (наприклад, {@code 1-2-3-4-5}),
 * тому формат спочатку перевіряється строго: 36 символів виду
 * {@code xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx}, де x - шістнадцяткова цифра.
 */
public final class UuidParser {

    /** Канонічний текстовий формат UUID (8-4-4-4-12 шістнадцяткових цифр). */
    private static final Pattern FORMAT =
            Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    private UuidParser() {
    }

    /**
     * Перетворює рядок на UUID. Пробіли на початку й у кінці ігноруються, регістр літер не важливий.
     *
     * @param text текстове подання UUID
     * @return UUID
     * @throws IllegalArgumentException якщо рядок порожній або має некоректний формат
     */
    public static UUID parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("UUID не введено");
        }
        String value = text.trim();
        if (!FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Некоректний формат UUID: '" + value
                    + "'. Очікується 36 символів виду xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx (0-9, a-f)");
        }
        return UUID.fromString(value);
    }
}
