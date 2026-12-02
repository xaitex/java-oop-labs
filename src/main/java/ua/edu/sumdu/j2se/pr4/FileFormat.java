package ua.edu.sumdu.j2se.pr4;

/**
 * Перерахування форматів електронної книги (фіксований набір допустимих значень).
 */
public enum FileFormat {
    /** Формат PDF. */
    PDF,
    /** Формат EPUB. */
    EPUB,
    /** Формат FB2. */
    FB2,
    /** Формат MOBI. */
    MOBI;

    /**
     * Повертає формат за його порядковим номером у меню (нумерація з 1).
     *
     * @param number номер формату від 1 до кількості констант
     * @return відповідна константа
     * @throws IllegalArgumentException якщо номер поза допустимим діапазоном
     */
    public static FileFormat fromNumber(int number) {
        FileFormat[] all = values();
        if (number < 1 || number > all.length) {
            throw new IllegalArgumentException("Номер формату має бути від 1 до " + all.length + "!");
        }
        return all[number - 1];
    }
}
