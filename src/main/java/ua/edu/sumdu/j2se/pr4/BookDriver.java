package ua.edu.sumdu.j2se.pr4;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Драйвер-клас із консольним меню для роботи з бібліотекою ({@link Library}) та книгами ({@link Book}).
 * Забезпечує безпечне зчитування з клавіатури, обробку винятків і демонстрацію
 * статичного лічильника, конструктора копіювання, агрегації та перерахування {@link Genre}.
 */
public class BookDriver {

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, "UTF-8");
        scanner.useLocale(Locale.US);
        printHeader();

        Library library = new Library("Міська бібліотека");
        library.addBook(new Book("Кобзар", "Тарас Шевченко", 2020, 350.00, 720, Genre.FICTION));
        library.addBook(new Book("Тигролови", "Іван Багряний", 2021, 280.50, 304, Genre.FICTION));
        library.addBook(new Book("Clean Code", "Robert Martin", 2019, 850.00, 464, Genre.TECHNOLOGY));

        boolean running = true;
        while (running) {
            System.out.println("\n=== КОНСОЛЬНЕ МЕНЮ ===");
            System.out.println("1. Створити новий об'єкт");
            System.out.println("2. Вивести інформацію про всі об'єкти");
            System.out.println("3. Створити копію книги (конструктор копіювання)");
            System.out.println("4. Продемонструвати статичний лічильник об'єктів");
            System.out.println("5. Показати книги за жанром");
            System.out.println("6. Завершити роботу");
            System.out.print("Ваш вибір: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    createBookInteractive(scanner, library);
                    break;
                case "2":
                    printAllBooks(library);
                    break;
                case "3":
                    copyBookInteractive(scanner, library);
                    break;
                case "4":
                    demonstrateCounter();
                    break;
                case "5":
                    printByGenre(scanner, library);
                    break;
                case "6":
                    System.out.println("Завершення роботи програми...");
                    running = false;
                    break;
                default:
                    System.out.println("Помилка: невідомий пункт меню! Введіть число від 1 до 6.");
            }
        }
        scanner.close();
    }

    /**
     * Виводить інформаційну шапку програми (лише в драйвері).
     */
    private static void printHeader() {
        System.out.println("==============================================");
        System.out.println(" Практична робота №6 (Варіант 2)");
        System.out.println(" Класи, статичні члени, агрегація, enum");
        System.out.println(" Предметна область: Книга / Бібліотека");
        System.out.println(" Виконав: Бруяка Віталій, група ІН-42");
        System.out.println("==============================================");
    }

    /**
     * Інтерактивно створює книгу й додає її до бібліотеки.
     *
     * @param scanner джерело введення
     * @param library бібліотека, до якої додається книга
     */
    private static void createBookInteractive(Scanner scanner, Library library) {
        System.out.println("\n--- Додавання нової книги ---");
        try {
            String title = readNonEmptyString(scanner, "Введіть назву книги: ");
            String author = readNonEmptyString(scanner, "Введіть автора книги: ");
            int year = readInt(scanner, "Введіть рік видання (1450-2026): ");
            double price = readDouble(scanner, "Введіть ціну книги (через крапку): ");
            int pages = readInt(scanner, "Введіть кількість сторінок: ");
            Genre genre = readGenre(scanner);
            Book newBook = new Book(title, author, year, price, pages, genre);
            library.addBook(newBook);
            System.out.println("Успішно додано: " + newBook);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації даних: " + e.getMessage());
            System.out.println("Об'єкт не створено. Спробуйте ще раз через меню.");
        }
    }

    /**
     * Створює копію вибраної книги конструктором копіювання й додає її до бібліотеки.
     *
     * @param scanner джерело введення
     * @param library бібліотека з книгами
     */
    private static void copyBookInteractive(Scanner scanner, Library library) {
        if (library.size() == 0) {
            System.out.println("Бібліотека порожня: копіювати нічого.");
            return;
        }
        printAllBooks(library);
        int number = readInt(scanner, "Введіть номер книги для копіювання: ");
        try {
            Book original = library.getBook(number);
            Book copy = new Book(original);
            library.addBook(copy);
            System.out.println("Копію створено: " + copy);
            System.out.println("equals(оригінал, копія) = " + original.equals(copy)
                    + ", той самий об'єкт = " + (original == copy));
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Демонструє роботу статичного поля-лічильника та статичного гетера {@link Book#getCount()}.
     * Створені тут книги не додаються до бібліотеки.
     */
    private static void demonstrateCounter() {
        System.out.println("\n--- Демонстрація статичного лічильника ---");
        System.out.println("Лічильник на початку: " + Book.getCount());

        Book temp = new Book("Тимчасова книга", "Невідомий автор", 2000, 100.0, 50, Genre.OTHER);
        System.out.println("Після створення нової книги: " + Book.getCount());

        Book copy = new Book(temp);
        System.out.println("Після створення копії: " + Book.getCount());

        try {
            new Book("", "Автор", 2000, 10.0, 10);
        } catch (IllegalArgumentException e) {
            System.out.println("Некоректна книга не створена: " + e.getMessage());
        }
        System.out.println("Після невдалої спроби створення: " + Book.getCount()
                + " (не змінився)");
        System.out.println("Тимчасові об'єкти: " + temp.getTitle() + ", " + copy.getTitle());
    }

    /**
     * Виводить список усіх книг бібліотеки та сумарну вартість.
     *
     * @param library бібліотека для виведення
     */
    private static void printAllBooks(Library library) {
        List<Book> books = library.getBooks();
        System.out.println("\n=== " + library.getName() + ": список книг (" + books.size() + ") ===");
        if (books.isEmpty()) {
            System.out.println("Список порожній.");
            return;
        }
        for (int i = 0; i < books.size(); i++) {
            System.out.println((i + 1) + ". " + books.get(i));
        }
        System.out.printf("Сумарна вартість: %.2f грн%n", library.getTotalPrice());
        System.out.println("Усього об'єктів Book створено: " + Book.getCount());
    }

    /**
     * Запитує жанр і виводить книги цього жанру.
     *
     * @param scanner джерело введення
     * @param library бібліотека для пошуку
     */
    private static void printByGenre(Scanner scanner, Library library) {
        Genre genre = readGenre(scanner);
        List<Book> found = library.findByGenre(genre);
        System.out.println("\n=== Жанр: " + genre + " (знайдено " + found.size() + ") ===");
        for (int i = 0; i < found.size(); i++) {
            System.out.println((i + 1) + ". " + found.get(i));
        }
    }

    /**
     * Показує список жанрів і зчитує коректний номер, поки користувач не введе правильний.
     *
     * @param scanner джерело введення
     * @return вибраний жанр
     */
    private static Genre readGenre(Scanner scanner) {
        Genre[] all = Genre.values();
        System.out.println("Жанри:");
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i]);
        }
        while (true) {
            int number = readInt(scanner, "Оберіть номер жанру: ");
            try {
                return Genre.fromNumber(number);
            } catch (IllegalArgumentException e) {
                System.out.println("Помилка: " + e.getMessage());
            }
        }
    }

    /**
     * Зчитує непорожній рядок із клавіатури.
     *
     * @param scanner джерело введення
     * @param prompt запрошення до введення
     * @return непорожній рядок без крайніх пробілів
     */
    private static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Помилка: поле не може бути порожнім!");
        }
    }

    /**
     * Зчитує ціле число з клавіатури, повторюючи запит при некоректному введенні.
     *
     * @param scanner джерело введення
     * @param prompt запрошення до введення
     * @return введене ціле число
     */
    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Помилка: введіть коректне ціле число!");
            }
        }
    }

    /**
     * Зчитує дійсне число з клавіатури (допускається кома або крапка), повторюючи запит при помилці.
     *
     * @param scanner джерело введення
     * @param prompt запрошення до введення
     * @return введене дійсне число
     */
    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Помилка: введіть коректне числове значення (наприклад 350.5)!");
            }
        }
    }
}
