package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Драйвер-клас із консольним меню для роботи зі спільним списком книг.
 * У одному списку {@code ArrayList<Book>} зберігаються об'єкти базового класу {@link Book}
 * та похідних класів {@link EBook} і {@link PaperBook}.
 * Забезпечує безпечне зчитування з клавіатури та обробку винятків.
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

        List<Book> books = new ArrayList<>();
        books.add(new Book("Кобзар", "Тарас Шевченко", 2020, 350.00, 720, Genre.FICTION));
        books.add(new EBook("Clean Code", "Robert Martin", 2019, 450.00, 464, Genre.TECHNOLOGY,
                FileFormat.PDF, 12.5));
        books.add(new PaperBook("Тигролови", "Іван Багряний", 2021, 280.50, 304, Genre.FICTION,
                CoverType.HARDCOVER, 520));

        boolean running = true;
        while (running) {
            System.out.println("\n=== КОНСОЛЬНЕ МЕНЮ ===");
            System.out.println("1. Створити книгу (Book)");
            System.out.println("2. Створити електронну книгу (EBook)");
            System.out.println("3. Створити паперову книгу (PaperBook)");
            System.out.println("4. Вивести інформацію про всі об'єкти");
            System.out.println("5. Продемонструвати поліморфізм");
            System.out.println("6. Завершити роботу");
            System.out.print("Ваш вибір: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    createBookInteractive(scanner, books);
                    break;
                case "2":
                    createEBookInteractive(scanner, books);
                    break;
                case "3":
                    createPaperBookInteractive(scanner, books);
                    break;
                case "4":
                    printAllBooks(books);
                    break;
                case "5":
                    demonstratePolymorphism(books);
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
        System.out.println(" Практична робота №7 (Варіант 2)");
        System.out.println(" Наслідування, поліморфізм, колекції ArrayList");
        System.out.println(" Предметна область: Book -> EBook, PaperBook");
        System.out.println(" Виконав: Бруяка Віталій, група ІН-42");
        System.out.println("==============================================");
    }

    /**
     * Інтерактивно створює книгу базового класу й додає її до списку.
     *
     * @param scanner джерело введення
     * @param books список, до якого додається книга
     */
    private static void createBookInteractive(Scanner scanner, List<Book> books) {
        System.out.println("\n--- Додавання нової книги ---");
        try {
            String title = readNonEmptyString(scanner, "Введіть назву книги: ");
            String author = readNonEmptyString(scanner, "Введіть автора книги: ");
            int year = readInt(scanner, "Введіть рік видання (1450-2026): ");
            double price = readDouble(scanner, "Введіть ціну книги (через крапку): ");
            int pages = readInt(scanner, "Введіть кількість сторінок: ");
            Genre genre = readGenre(scanner);
            Book book = new Book(title, author, year, price, pages, genre);
            books.add(book);
            System.out.println("Успішно додано: " + book);
        } catch (IllegalArgumentException e) {
            printCreationError(e);
        }
    }

    /**
     * Інтерактивно створює електронну книгу й додає її до списку.
     *
     * @param scanner джерело введення
     * @param books список, до якого додається книга
     */
    private static void createEBookInteractive(Scanner scanner, List<Book> books) {
        System.out.println("\n--- Додавання електронної книги ---");
        try {
            String title = readNonEmptyString(scanner, "Введіть назву книги: ");
            String author = readNonEmptyString(scanner, "Введіть автора книги: ");
            int year = readInt(scanner, "Введіть рік видання (1450-2026): ");
            double price = readDouble(scanner, "Введіть ціну книги (через крапку): ");
            int pages = readInt(scanner, "Введіть кількість сторінок: ");
            Genre genre = readGenre(scanner);
            FileFormat format = readFileFormat(scanner);
            double size = readDouble(scanner, "Введіть розмір файлу в МБ (через крапку): ");
            EBook book = new EBook(title, author, year, price, pages, genre, format, size);
            books.add(book);
            System.out.println("Успішно додано: " + book);
        } catch (IllegalArgumentException e) {
            printCreationError(e);
        }
    }

    /**
     * Інтерактивно створює паперову книгу й додає її до списку.
     *
     * @param scanner джерело введення
     * @param books список, до якого додається книга
     */
    private static void createPaperBookInteractive(Scanner scanner, List<Book> books) {
        System.out.println("\n--- Додавання паперової книги ---");
        try {
            String title = readNonEmptyString(scanner, "Введіть назву книги: ");
            String author = readNonEmptyString(scanner, "Введіть автора книги: ");
            int year = readInt(scanner, "Введіть рік видання (1450-2026): ");
            double price = readDouble(scanner, "Введіть ціну книги (через крапку): ");
            int pages = readInt(scanner, "Введіть кількість сторінок: ");
            Genre genre = readGenre(scanner);
            CoverType cover = readCoverType(scanner);
            int weight = readInt(scanner, "Введіть вагу книги в грамах: ");
            PaperBook book = new PaperBook(title, author, year, price, pages, genre, cover, weight);
            books.add(book);
            System.out.println("Успішно додано: " + book);
        } catch (IllegalArgumentException e) {
            printCreationError(e);
        }
    }

    /**
     * Виводить повідомлення про помилку валідації під час створення об'єкта.
     *
     * @param e виняток, що виник під час створення
     */
    private static void printCreationError(IllegalArgumentException e) {
        System.out.println("Помилка валідації даних: " + e.getMessage());
        System.out.println("Об'єкт не створено. Спробуйте ще раз через меню.");
    }

    /**
     * Виводить усі об'єкти списку через посилання на базовий тип {@link Book}.
     * Для кожного об'єкта автоматично викликається перевизначений метод {@code toString()}.
     *
     * @param books список книг для виведення
     */
    private static void printAllBooks(List<Book> books) {
        System.out.println("\n=== Список книг (" + books.size() + ") ===");
        if (books.isEmpty()) {
            System.out.println("Список порожній.");
            return;
        }
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            System.out.println((i + 1) + ". " + book);
        }
    }

    /**
     * Демонструє поліморфізм: усі об'єкти зберігаються в одному списку {@code List<Book>},
     * а виклики {@code getType()} і {@code toString()} через посилання на базовий тип
     * виконують версії методів фактичного класу об'єкта (Book, EBook або PaperBook).
     *
     * @param books список книг різних типів
     */
    private static void demonstratePolymorphism(List<Book> books) {
        System.out.println("\n--- Демонстрація поліморфізму ---");
        if (books.isEmpty()) {
            System.out.println("Список порожній.");
            return;
        }
        int bookCount = 0;
        int ebookCount = 0;
        int paperCount = 0;
        for (Book book : books) {
            System.out.println("[" + book.getType() + "] " + book.getTitle());
            System.out.println("    " + book);
            if (book instanceof EBook) {
                ebookCount++;
            } else if (book instanceof PaperBook) {
                paperCount++;
            } else {
                bookCount++;
            }
        }
        System.out.println("Book: " + bookCount + ", EBook: " + ebookCount
                + ", PaperBook: " + paperCount);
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
     * Показує список форматів файлу й зчитує коректний номер.
     *
     * @param scanner джерело введення
     * @return вибраний формат
     */
    private static FileFormat readFileFormat(Scanner scanner) {
        FileFormat[] all = FileFormat.values();
        System.out.println("Формати файлу:");
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i]);
        }
        while (true) {
            int number = readInt(scanner, "Оберіть номер формату: ");
            try {
                return FileFormat.fromNumber(number);
            } catch (IllegalArgumentException e) {
                System.out.println("Помилка: " + e.getMessage());
            }
        }
    }

    /**
     * Показує список типів обкладинки й зчитує коректний номер.
     *
     * @param scanner джерело введення
     * @return вибраний тип обкладинки
     */
    private static CoverType readCoverType(Scanner scanner) {
        CoverType[] all = CoverType.values();
        System.out.println("Типи обкладинки:");
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i]);
        }
        while (true) {
            int number = readInt(scanner, "Оберіть номер обкладинки: ");
            try {
                return CoverType.fromNumber(number);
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
