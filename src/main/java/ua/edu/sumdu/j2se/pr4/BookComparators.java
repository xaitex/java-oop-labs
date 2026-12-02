package ua.edu.sumdu.j2se.pr4;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

/**
 * Набір альтернативних критеріїв сортування книг (інтерфейс {@link Comparator}).
 * <p>
 * Кожен критерій - це анонімний внутрішній клас, який реалізує {@code Comparator<Book>}
 * і перевизначає метод {@code compare(Book, Book)}. На відміну від природного порядку
 * {@link Book#compareTo(Book)} (інтерфейс {@link Comparable}, лише за назвою), компаратори дають змогу
 * сортувати той самий список за різними атрибутами, не змінюючи клас {@link Book}.
 * <p>
 * Щоб порядок був однозначним, кожен компаратор у разі рівності основного ключа
 * додатково порівнює книги в природному порядку (за назвою, автором, роком і видом).
 * Лямбда-вирази та Stream API не використовуються.
 */
public final class BookComparators {

    /** Порівняння рядків за правилами українського алфавіту (Ґ, Є, І, Ї на своїх місцях). */
    private static final Collator UKRAINIAN = Collator.getInstance(Locale.forLanguageTag("uk-UA"));

    /**
     * За назвою (А-Я): той самий порядок, що й природний порядок {@link Comparable}.
     */
    public static final Comparator<Book> BY_TITLE = new Comparator<Book>() {
        @Override
        public int compare(Book o1, Book o2) {
            return o1.compareTo(o2);
        }
    };

    /**
     * За автором (А-Я, за українським алфавітом); книги одного автора - за назвою.
     */
    public static final Comparator<Book> BY_AUTHOR = new Comparator<Book>() {
        @Override
        public int compare(Book o1, Book o2) {
            int result = UKRAINIAN.compare(o1.getAuthor(), o2.getAuthor());
            if (result == 0) {
                result = o1.getAuthor().compareTo(o2.getAuthor());
            }
            if (result == 0) {
                result = o1.compareTo(o2);
            }
            return result;
        }
    };

    /**
     * За роком видання: спочатку найновіші; книги одного року - за назвою.
     */
    public static final Comparator<Book> BY_YEAR_DESC = new Comparator<Book>() {
        @Override
        public int compare(Book o1, Book o2) {
            int result = Integer.compare(o2.getYear(), o1.getYear());
            if (result == 0) {
                result = o1.compareTo(o2);
            }
            return result;
        }
    };

    /**
     * За ціною: від найдешевшої до найдорожчої; книги з однаковою ціною - за назвою.
     */
    public static final Comparator<Book> BY_PRICE_ASC = new Comparator<Book>() {
        @Override
        public int compare(Book o1, Book o2) {
            int result = Double.compare(o1.getPrice(), o2.getPrice());
            if (result == 0) {
                result = o1.compareTo(o2);
            }
            return result;
        }
    };

    /**
     * За видом книги ({@link Book#getType()}, А-Я); книги одного виду - за назвою.
     */
    public static final Comparator<Book> BY_TYPE = new Comparator<Book>() {
        @Override
        public int compare(Book o1, Book o2) {
            int result = UKRAINIAN.compare(o1.getType(), o2.getType());
            if (result == 0) {
                result = o1.compareTo(o2);
            }
            return result;
        }
    };

    /** Утилітний клас: створювати об'єкти не потрібно. */
    private BookComparators() {
    }
}
