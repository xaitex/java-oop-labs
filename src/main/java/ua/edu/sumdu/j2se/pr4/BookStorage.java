package ua.edu.sumdu.j2se.pr4;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Спільний інтерфейс сховищ, що зберігають бібліотеку (назву, адресу та книги з кількістю примірників) у файлі.
 * Реалізації: {@link TextFileStorage} (input.txt) та {@link JsonFileStorage} (input.json).
 */
public interface BookStorage {

    /**
     * Повертає шлях до файлу сховища.
     *
     * @return шлях до файлу
     */
    Path getPath();

    /**
     * Зчитує файл і відновлює бібліотеку: створює об'єкти відповідних класів і додає їх
     * методом {@link Library#addNewBook(Book, int)}, тож однакові записи об'єднуються.
     * Некоректні записи пропускаються, а опис помилки додається до результату.
     *
     * @return бібліотека та список повідомлень про пропущені записи
     * @throws IOException якщо файл не вдалося прочитати
     * @throws IllegalArgumentException якщо структура файлу пошкоджена настільки, що його неможливо розібрати
     */
    LoadResult load() throws IOException;

    /**
     * Записує бібліотеку у файл, повністю замінюючи його попередній вміст.
     *
     * @param library бібліотека
     * @throws IOException якщо файл не вдалося записати
     */
    void save(Library library) throws IOException;

    /**
     * Безпечно замінює вміст файлу: спочатку записує тимчасовий файл, а потім переміщує його на місце
     * цільового, щоб збій під час запису не зіпсував попередні дані.
     *
     * @param target цільовий файл
     * @param content новий вміст
     * @throws IOException якщо запис або переміщення не вдалися
     */
    static void writeSafely(Path target, String content) throws IOException {
        Path absolute = target.toAbsolutePath();
        Path temp = absolute.resolveSibling(absolute.getFileName() + ".tmp");
        Files.writeString(temp, content, StandardCharsets.UTF_8);
        Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING);
    }
}
