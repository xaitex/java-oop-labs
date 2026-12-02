package ua.edu.sumdu.j2se.pr4;

/**
 * Перерахування типів обкладинки паперової книги (фіксований набір допустимих значень).
 */
public enum CoverType {
    /** Тверда обкладинка. */
    HARDCOVER("Тверда"),
    /** М'яка обкладинка. */
    PAPERBACK("М'яка");

    private final String displayName;

    /**
     * Створює константу типу обкладинки з українською назвою.
     *
     * @param displayName назва типу обкладинки для відображення
     */
    CoverType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Повертає назву типу обкладинки для відображення.
     *
     * @return українська назва типу обкладинки
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Повертає тип обкладинки за його порядковим номером у меню (нумерація з 1).
     *
     * @param number номер типу від 1 до кількості констант
     * @return відповідна константа
     * @throws IllegalArgumentException якщо номер поза допустимим діапазоном
     */
    public static CoverType fromNumber(int number) {
        CoverType[] all = values();
        if (number < 1 || number > all.length) {
            throw new IllegalArgumentException("Номер обкладинки має бути від 1 до " + all.length + "!");
        }
        return all[number - 1];
    }

    @Override
    public String toString() {
        return displayName;
    }
}
