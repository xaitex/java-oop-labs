package ua.edu.sumdu.j2se.pr4;

/**
 * Власний виняток: некоректне значення поля книги або позиції фонду
 * (порожня назва, рік поза межами, від'ємна ціна, не число замість числа, недопустима кількість тощо).
 * Кидається в сетерах і конструкторах класів предметної області, у {@link BookFactory}
 * під час розбору тексту та в {@link Library} при некоректній кількості примірників.
 *
 * <p>Виняток успадковує {@link IllegalArgumentException}: некоректне значення - це некоректний аргумент
 * методу, тому код, який уже перехоплює {@code IllegalArgumentException} (зчитування файлів, GUI),
 * продовжує працювати, а новий код може перехопити саме цей виняток і дізнатися, яке поле помилкове.</p>
 */
public class InvalidFieldValueException extends IllegalArgumentException {

    private final String field;
    private final String value;

    /**
     * Створює виняток для поля з некоректним значенням.
     *
     * @param field назва поля (як у {@link Book#toFieldMap()}, наприклад {@code year}, або {@code quantity})
     * @param value некоректне значення (зберігається як текст)
     * @param message зрозуміле користувачу повідомлення
     */
    public InvalidFieldValueException(String field, Object value, String message) {
        super(message);
        this.field = field;
        this.value = String.valueOf(value);
    }

    /**
     * Повертає назву поля з некоректним значенням.
     *
     * @return назва поля
     */
    public String getField() {
        return field;
    }

    /**
     * Повертає некоректне значення у вигляді тексту.
     *
     * @return значення, яке не пройшло перевірку
     */
    public String getValue() {
        return value;
    }

    /**
     * Повертає підпис поля українською (наприклад, «Рік видання» для {@code year}).
     *
     * @return підпис поля
     */
    public String getFieldLabel() {
        return BookFactory.fieldLabel(field);
    }
}
