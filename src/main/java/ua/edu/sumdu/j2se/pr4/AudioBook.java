package ua.edu.sumdu.j2se.pr4;

import java.util.Objects;

/**
 * Аудіокнига: похідний клас від {@link Book}.
 * Додає диктора та тривалість аудіозапису у хвилинах.
 */
public class AudioBook extends Book {
    /** Максимально допустима тривалість аудіокниги (хв). */
    private static final int MAX_DURATION_MINUTES = 10000;

    private String narrator;
    private int durationMinutes;

    /**
     * Створює аудіокнигу з валідацією всіх параметрів.
     *
     * @param title           назва книги (не порожня)
     * @param author          автор книги (не порожній)
     * @param year            рік видання (від 1450 до 2026)
     * @param price           ціна книги (не від'ємна)
     * @param pages           кількість сторінок оригіналу (більше 0)
     * @param genre           жанр книги (не null)
     * @param narrator        диктор озвучування (не порожній)
     * @param durationMinutes тривалість у хвилинах (від 1 до 10000)
     * @throws IllegalArgumentException якщо будь-який параметр некоректний
     */
    public AudioBook(String title, String author, int year, double price, int pages, Genre genre,
                     String narrator, int durationMinutes) {
        super(title, author, year, price, pages, genre);
        setNarrator(narrator);
        setDurationMinutes(durationMinutes);
    }

    /**
     * Повертає ім'я диктора.
     *
     * @return ім'я диктора
     */
    public String getNarrator() {
        return narrator;
    }

    /**
     * Встановлює ім'я диктора.
     *
     * @param narrator ім'я диктора (не null і не порожнє)
     * @throws IllegalArgumentException якщо рядок порожній або null
     */
    public void setNarrator(String narrator) {
        if (narrator == null || narrator.trim().isEmpty()) {
            throw new IllegalArgumentException("Ім'я диктора не може бути порожнім!");
        }
        this.narrator = narrator.trim();
    }

    /**
     * Повертає тривалість аудіокниги у хвилинах.
     *
     * @return тривалість у хвилинах
     */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * Встановлює тривалість аудіокниги у хвилинах.
     *
     * @param durationMinutes тривалість (від 1 до 10000 хв)
     * @throws IllegalArgumentException якщо значення поза допустимим діапазоном
     */
    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0 || durationMinutes > MAX_DURATION_MINUTES) {
            throw new IllegalArgumentException(
                    "Тривалість має бути більшою за 0 і не більшою за " + MAX_DURATION_MINUTES + " хв!");
        }
        this.durationMinutes = durationMinutes;
    }

    /**
     * Повертає відформатовану тривалість у вигляді "X год Y хв".
     *
     * @return рядок із тривалістю
     */
    public String getFormattedDuration() {
        int hours = durationMinutes / 60;
        int minutes = durationMinutes % 60;
        if (hours == 0) {
            return minutes + " хв";
        }
        return hours + " год " + minutes + " хв";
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
        return durationMinutes == other.durationMinutes
                && Objects.equals(narrator, other.narrator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), narrator, durationMinutes);
    }
}
