package ua.edu.sumdu.j2se.pr4;

import java.util.Map;
import java.util.Objects;

/**
 * Аудіокнига: похідний клас від {@link Book}.
 * Додає диктора (читця) та тривалість звучання.
 * Кількість сторінок, успадкована від {@link Book}, означає обсяг друкованого оригіналу.
 */
public class AudioBook extends Book {
    /** Максимально допустима тривалість (хв) — 100 годин. */
    private static final int MAX_DURATION_MINUTES = 6000;

    private String narrator;
    private int durationMinutes;

    /**
     * Створює аудіокнигу з валідацією всіх параметрів.
     *
     * @param title назва книги (не порожня)
     * @param author автор книги (не порожній)
     * @param year рік видання (від 1450 до 2026)
     * @param price ціна книги (не від'ємна)
     * @param pages кількість сторінок друкованого оригіналу (більше 0)
     * @param genre жанр книги (не null)
     * @param narrator диктор, що читає книгу (не порожній)
     * @param durationMinutes тривалість у хвилинах (більше 0 і не більше 6000)
     * @throws IllegalArgumentException якщо будь-який параметр некоректний
     */
    public AudioBook(String title, String author, int year, double price, int pages, Genre genre,
                     String narrator, int durationMinutes) {
        super(title, author, year, price, pages, genre);
        setNarrator(narrator);
        setDurationMinutes(durationMinutes);
    }

    /**
     * Повертає диктора.
     *
     * @return ім'я диктора
     */
    public String getNarrator() { return narrator; }

    /**
     * Встановлює диктора.
     *
     * @param narrator ім'я диктора (не null і не порожнє)
     * @throws InvalidFieldValueException якщо значення порожнє або null
     */
    public void setNarrator(String narrator) {
        if (narrator == null || narrator.trim().isEmpty()) {
            throw new InvalidFieldValueException("narrator", narrator, "Диктор не може бути порожнім!");
        }
        this.narrator = narrator.trim();
    }

    /**
     * Повертає тривалість звучання.
     *
     * @return тривалість у хвилинах
     */
    public int getDurationMinutes() { return durationMinutes; }

    /**
     * Встановлює тривалість звучання.
     *
     * @param durationMinutes тривалість у хвилинах (більше 0 і не більше 6000)
     * @throws InvalidFieldValueException якщо тривалість поза допустимим діапазоном
     */
    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0 || durationMinutes > MAX_DURATION_MINUTES) {
            throw new InvalidFieldValueException("durationMinutes", durationMinutes,
                    "Тривалість має бути більшою за 0 і не більшою за " + MAX_DURATION_MINUTES + " хв!");
        }
        this.durationMinutes = durationMinutes;
    }

    /**
     * Повертає тривалість у зручному для читання вигляді, наприклад {@code "8 год 05 хв"}.
     *
     * @return відформатована тривалість
     */
    public String getFormattedDuration() {
        return String.format("%d год %02d хв", durationMinutes / 60, durationMinutes % 60);
    }

    /**
     * Повертає поля для збереження у файл: поля базового класу плюс диктор і тривалість.
     *
     * @return упорядкована мапа полів об'єкта
     */
    @Override
    public Map<String, Object> toFieldMap() {
        Map<String, Object> fields = super.toFieldMap();
        fields.put("narrator", narrator);
        fields.put("durationMinutes", durationMinutes);
        return fields;
    }

    /**
     * Повертає назву виду книги (перевизначення методу базового класу).
     *
     * @return {@code "Аудіокнига"}
     */
    @Override
    public String getType() {
        return "Аудіокнига";
    }

    /**
     * Повертає текстове подання аудіокниги: дані базового класу плюс диктор і тривалість.
     *
     * @return рядок з даними аудіокниги
     */
    @Override
    public String toString() {
        String base = super.toString();
        return base.substring(0, base.length() - 1)
                + String.format(", narrator='%s', duration=%s}", narrator, getFormattedDuration());
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        AudioBook other = (AudioBook) o;
        return durationMinutes == other.durationMinutes && Objects.equals(narrator, other.narrator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), narrator, durationMinutes);
    }
}
