package ua.edu.sumdu.j2se.pr4;

/**
 * Перерахування жанрів книги (фіксований набір допустимих значень).
 */
public enum Genre {
    /** Художня література. */
    FICTION("Художня література"),
    /** Фентезі та фантастика. */
    FANTASY("Фентезі"),
    /** Наукова література. */
    SCIENCE("Наукова література"),
    /** Технічна література та програмування. */
    TECHNOLOGY("Технічна література"),
    /** Історична література. */
    HISTORY("Історія"),
    /** Інший жанр (значення за замовчуванням). */
    OTHER("Інше");

    private final String displayName;

    /**
     * Створює константу жанру з українською назвою.
     *
     * @param displayName назва жанру для відображення користувачу
     */
    Genre(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Повертає назву жанру для відображення.
     *
     * @return українська назва жанру
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Повертає жанр за його порядковим номером у меню (нумерація з 1).
     *
     * @param number номер жанру від 1 до кількості констант
     * @return відповідна константа
     * @throws IllegalArgumentException якщо номер поза допустимим діапазоном
     */
    public static Genre fromNumber(int number) {
        Genre[] all = values();
        if (number < 1 || number > all.length) {
            throw new IllegalArgumentException("Номер жанру має бути від 1 до " + all.length + "!");
        }
        return all[number - 1];
    }

    @Override
    public String toString() {
        return displayName;
    }
}
