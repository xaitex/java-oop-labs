package ua.edu.sumdu.j2se.pr4;

import java.util.Map;
import java.util.Objects;

/**
 * Шкільний підручник: похідний клас від {@link PaperBook}.
 * Підручник є паперовою книгою, тому успадковує обкладинку та вагу,
 * і додає навчальний предмет та клас, для якого він призначений.
 */
public class Textbook extends PaperBook {
    /** Мінімальний номер класу. */
    private static final int MIN_GRADE = 1;
    /** Максимальний номер класу. */
    private static final int MAX_GRADE = 12;

    private String subject;
    private int gradeLevel;

    /**
     * Створює підручник з валідацією всіх параметрів.
     *
     * @param title назва книги (не порожня)
     * @param author автор книги (не порожній)
     * @param year рік видання (від 1450 до 2026)
     * @param price ціна книги (не від'ємна)
     * @param pages кількість сторінок (більше 0)
     * @param genre жанр книги (не null)
     * @param coverType тип обкладинки (не null)
     * @param weightGrams вага в грамах (більше 0 і не більше 10000)
     * @param subject навчальний предмет (не порожній)
     * @param gradeLevel клас (від 1 до 12)
     * @throws IllegalArgumentException якщо будь-який параметр некоректний
     */
    public Textbook(String title, String author, int year, double price, int pages, Genre genre,
                    CoverType coverType, int weightGrams, String subject, int gradeLevel) {
        super(title, author, year, price, pages, genre, coverType, weightGrams);
        setSubject(subject);
        setGradeLevel(gradeLevel);
    }

    /**
     * Повертає навчальний предмет.
     *
     * @return предмет
     */
    public String getSubject() { return subject; }

    /**
     * Встановлює навчальний предмет.
     *
     * @param subject предмет (не null і не порожній)
     * @throws InvalidFieldValueException якщо значення порожнє або null
     */
    public void setSubject(String subject) {
        if (subject == null || subject.trim().isEmpty()) {
            throw new InvalidFieldValueException("subject", subject, "Предмет не може бути порожнім!");
        }
        this.subject = subject.trim();
    }

    /**
     * Повертає клас, для якого призначено підручник.
     *
     * @return номер класу
     */
    public int getGradeLevel() { return gradeLevel; }

    /**
     * Встановлює клас, для якого призначено підручник.
     *
     * @param gradeLevel номер класу (від 1 до 12)
     * @throws InvalidFieldValueException якщо номер поза допустимим діапазоном
     */
    public void setGradeLevel(int gradeLevel) {
        if (gradeLevel < MIN_GRADE || gradeLevel > MAX_GRADE) {
            throw new InvalidFieldValueException("gradeLevel", gradeLevel,
                    "Клас має бути в межах від " + MIN_GRADE + " до " + MAX_GRADE + "!");
        }
        this.gradeLevel = gradeLevel;
    }

    /**
     * Визначає ступінь освіти за номером класу (НУШ: 1–4, 5–9, 10–12).
     *
     * @return {@code "початкова школа"}, {@code "базова школа"} або {@code "профільна школа"}
     */
    public String getSchoolLevel() {
        if (gradeLevel <= 4) {
            return "початкова школа";
        }
        if (gradeLevel <= 9) {
            return "базова школа";
        }
        return "профільна школа";
    }

    /**
     * Повертає поля для збереження у файл: поля паперової книги плюс предмет і клас.
     *
     * @return упорядкована мапа полів об'єкта
     */
    @Override
    public Map<String, Object> toFieldMap() {
        Map<String, Object> fields = super.toFieldMap();
        fields.put("subject", subject);
        fields.put("gradeLevel", gradeLevel);
        return fields;
    }

    /**
     * Повертає назву виду книги (перевизначення методу класу {@link PaperBook}).
     *
     * @return {@code "Підручник"}
     */
    @Override
    public String getType() {
        return "Підручник";
    }

    /**
     * Повертає текстове подання підручника: дані паперової книги плюс предмет і клас.
     *
     * @return рядок з даними підручника
     */
    @Override
    public String toString() {
        String base = super.toString();
        return base.substring(0, base.length() - 1)
                + String.format(", subject='%s', grade=%d (%s)}", subject, gradeLevel, getSchoolLevel());
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        Textbook other = (Textbook) o;
        return gradeLevel == other.gradeLevel && Objects.equals(subject, other.subject);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), subject, gradeLevel);
    }
}
