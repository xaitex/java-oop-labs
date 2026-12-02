package ua.edu.sumdu.j2se.pr4;

import java.util.Map;
import java.util.Objects;

/**
 * Паперова книга: похідний клас від {@link Book}.
 * Додає тип обкладинки та вагу.
 */
public class PaperBook extends Book {
    /** Максимально допустима вага книги (г). */
    private static final int MAX_WEIGHT_GRAMS = 10000;

    private CoverType coverType;
    private int weightGrams;

    /**
     * Створює паперову книгу з валідацією всіх параметрів.
     *
     * @param title назва книги (не порожня)
     * @param author автор книги (не порожній)
     * @param year рік видання (від 1450 до 2026)
     * @param price ціна книги (не від'ємна)
     * @param pages кількість сторінок (більше 0)
     * @param genre жанр книги (не null)
     * @param coverType тип обкладинки (не null)
     * @param weightGrams вага в грамах (більше 0 і не більше 10000)
     * @throws IllegalArgumentException якщо будь-який параметр некоректний
     */
    public PaperBook(String title, String author, int year, double price, int pages, Genre genre,
                     CoverType coverType, int weightGrams) {
        super(title, author, year, price, pages, genre);
        setCoverType(coverType);
        setWeightGrams(weightGrams);
    }

    /**
     * Повертає тип обкладинки.
     *
     * @return тип обкладинки
     */
    public CoverType getCoverType() { return coverType; }

    /**
     * Встановлює тип обкладинки.
     *
     * @param coverType новий тип (не null)
     * @throws InvalidFieldValueException якщо тип дорівнює null
     */
    public void setCoverType(CoverType coverType) {
        if (coverType == null) {
            throw new InvalidFieldValueException("coverType", coverType, "Тип обкладинки не може бути null!");
        }
        this.coverType = coverType;
    }

    /**
     * Повертає вагу книги.
     *
     * @return вага в грамах
     */
    public int getWeightGrams() { return weightGrams; }

    /**
     * Встановлює вагу книги.
     *
     * @param weightGrams вага в грамах (більше 0 і не більше 10000)
     * @throws InvalidFieldValueException якщо вага поза допустимим діапазоном
     */
    public void setWeightGrams(int weightGrams) {
        if (weightGrams <= 0 || weightGrams > MAX_WEIGHT_GRAMS) {
            throw new InvalidFieldValueException("weightGrams", weightGrams,
                    "Вага має бути більшою за 0 і не більшою за " + MAX_WEIGHT_GRAMS + " г!");
        }
        this.weightGrams = weightGrams;
    }

    /**
     * Повертає поля для збереження у файл: поля базового класу плюс обкладинка та вага.
     *
     * @return упорядкована мапа полів об'єкта
     */
    @Override
    public Map<String, Object> toFieldMap() {
        Map<String, Object> fields = super.toFieldMap();
        fields.put("coverType", coverType.name());
        fields.put("weightGrams", weightGrams);
        return fields;
    }

    /**
     * Повертає назву виду книги (перевизначення методу базового класу).
     *
     * @return {@code "Паперова книга"}
     */
    @Override
    public String getType() {
        return "Паперова книга";
    }

    /**
     * Повертає текстове подання паперової книги: дані базового класу плюс обкладинка та вага.
     *
     * @return рядок з даними паперової книги
     */
    @Override
    public String toString() {
        String base = super.toString();
        return base.substring(0, base.length() - 1)
                + String.format(", cover=%s, weight=%d г}", coverType, weightGrams);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        PaperBook other = (PaperBook) o;
        return coverType == other.coverType && weightGrams == other.weightGrams;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), coverType, weightGrams);
    }
}
