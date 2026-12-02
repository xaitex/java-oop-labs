package ua.edu.sumdu.j2se.pr4;

import java.util.Map;
import java.util.Objects;

/**
 * Електронна книга: похідний клас від {@link Book}.
 * Додає формат файлу та його розмір.
 */
public class EBook extends Book {
    /** Максимально допустимий розмір файлу (МБ). */
    private static final double MAX_SIZE_MB = 5000.0;

    private FileFormat fileFormat;
    private double fileSizeMb;

    /**
     * Створює електронну книгу з валідацією всіх параметрів.
     *
     * @param title назва книги (не порожня)
     * @param author автор книги (не порожній)
     * @param year рік видання (від 1450 до 2026)
     * @param price ціна книги (не від'ємна)
     * @param pages кількість сторінок (більше 0)
     * @param genre жанр книги (не null)
     * @param fileFormat формат файлу (не null)
     * @param fileSizeMb розмір файлу в мегабайтах (більше 0 і не більше 5000)
     * @throws IllegalArgumentException якщо будь-який параметр некоректний
     */
    public EBook(String title, String author, int year, double price, int pages, Genre genre,
                 FileFormat fileFormat, double fileSizeMb) {
        super(title, author, year, price, pages, genre);
        setFileFormat(fileFormat);
        setFileSizeMb(fileSizeMb);
    }

    /**
     * Повертає формат файлу.
     *
     * @return формат файлу
     */
    public FileFormat getFileFormat() { return fileFormat; }

    /**
     * Встановлює формат файлу.
     *
     * @param fileFormat новий формат (не null)
     * @throws InvalidFieldValueException якщо формат дорівнює null
     */
    public void setFileFormat(FileFormat fileFormat) {
        if (fileFormat == null) {
            throw new InvalidFieldValueException("fileFormat", fileFormat, "Формат файлу не може бути null!");
        }
        this.fileFormat = fileFormat;
    }

    /**
     * Повертає розмір файлу.
     *
     * @return розмір файлу в мегабайтах
     */
    public double getFileSizeMb() { return fileSizeMb; }

    /**
     * Встановлює розмір файлу.
     *
     * @param fileSizeMb розмір у мегабайтах (більше 0 і не більше 5000)
     * @throws InvalidFieldValueException якщо розмір поза допустимим діапазоном
     */
    public void setFileSizeMb(double fileSizeMb) {
        if (Double.isNaN(fileSizeMb) || fileSizeMb <= 0 || fileSizeMb > MAX_SIZE_MB) {
            throw new InvalidFieldValueException("fileSizeMb", fileSizeMb,
                    "Розмір файлу має бути більшим за 0 і не більшим за " + (int) MAX_SIZE_MB + " МБ!");
        }
        this.fileSizeMb = fileSizeMb;
    }

    /**
     * Повертає поля для збереження у файл: поля базового класу плюс формат і розмір файлу.
     *
     * @return упорядкована мапа полів об'єкта
     */
    @Override
    public Map<String, Object> toFieldMap() {
        Map<String, Object> fields = super.toFieldMap();
        fields.put("fileFormat", fileFormat.name());
        fields.put("fileSizeMb", fileSizeMb);
        return fields;
    }

    /**
     * Повертає назву виду книги (перевизначення методу базового класу).
     *
     * @return {@code "Електронна книга"}
     */
    @Override
    public String getType() {
        return "Електронна книга";
    }

    /**
     * Повертає текстове подання електронної книги: дані базового класу плюс формат і розмір.
     *
     * @return рядок з даними електронної книги
     */
    @Override
    public String toString() {
        String base = super.toString();
        return base.substring(0, base.length() - 1)
                + String.format(", format=%s, size=%.1f МБ}", fileFormat, fileSizeMb);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        EBook other = (EBook) o;
        return fileFormat == other.fileFormat
                && Double.compare(fileSizeMb, other.fileSizeMb) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), fileFormat, fileSizeMb);
    }
}
