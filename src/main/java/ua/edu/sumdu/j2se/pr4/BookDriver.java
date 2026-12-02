package ua.edu.sumdu.j2se.pr4;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Драйвер-клас із консольним меню для роботи зі спільним списком книг.
 * Ієрархія: {@link Book} -> {@link EBook}, {@link PaperBook}, {@link AudioBook};
 * {@link PaperBook} -> {@link Textbook}.
 * Об'єкти всіх типів зберігаються в одному списку {@code ArrayList<Book>}.
 * Під час запуску колекція заповнюється даними з файлу (input.txt або input.json),
 * а під час завершення роботи її актуальний вміст записується назад у той самий файл.
 */
public class BookDriver {

    /** Текстовий файл даних (основне завдання). */
    private static final String TXT_FILE = "input.txt";
    /** JSON-файл даних (додаткове завдання). */
    private static final String JSON_FILE = "input.json";

    /**
     * Дані, спільні для всіх видів книг (поля базового класу {@link Book}).
     */
    private record BookData(String title, String author, int year, double price, int pages, Genre genre) {
    }

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, "UTF-8");
        scanner.useLocale(Locale.US);
        printHeader();

        ArrayList<Book> books = new ArrayList<>();
        try {
            BookStorage storage = chooseStorage(scanner);
            boolean fileHadProblems = loadBooks(storage, books);
            try {
                runMenu(scanner, books);
            } catch (NoSuchElementException e) {
                System.out.println("\nВведення завершено — завершення роботи програми...");
            }
            saveBooks(storage, books, fileHadProblems);
        } catch (NoSuchElementException e) {
            System.out.println("\nВведення завершено до вибору файлу — програму зупинено без змін у файлах.");
        }
        scanner.close();
    }

    /**
     * Головний цикл консольного меню.
     *
     * @param scanner джерело введення
     * @param books колекція книг
     * @throws NoSuchElementException якщо введення закінчилося (кінець потоку)
     */
    private static void runMenu(Scanner scanner, List<Book> books) {
        boolean running = true;
        while (running) {
            System.out.println("\n=== ГОЛОВНЕ МЕНЮ ===");
            System.out.println("1. Пошук об'єкта");
            System.out.println("2. Створити новий об'єкт");
            System.out.println("3. Вивести інформацію про всі об'єкти");
            System.out.println("4. Завершити роботу програми (зі збереженням у файл)");
            System.out.print("Ваш вибір: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    searchMenu(scanner, books);
                    break;
                case "2":
                    createObjectMenu(scanner, books);
                    break;
                case "3":
                    printAllBooks(books);
                    break;
                case "4":
                    System.out.println("Завершення роботи програми...");
                    running = false;
                    break;
                default:
                    System.out.println("Помилка: невідомий пункт меню! Введіть число від 1 до 4.");
            }
        }
    }

    /**
     * Підменю пошуку: користувач обирає критерій пошуку або повертається до головного меню.
     * Після кожного пошуку підменю показується знову, щоб можна було виконати кілька пошуків поспіль.
     * Пошук не змінює колекцію: методи пошуку лише читають її та повертають новий список результатів.
     *
     * @param scanner джерело введення
     * @param books колекція книг
     */
    private static void searchMenu(Scanner scanner, List<Book> books) {
        while (true) {
            System.out.println("\n--- Пошук об'єкта ---");
            System.out.println("1. За назвою (частина назви)");
            System.out.println("2. За автором (частина імені)");
            System.out.println("3. За роком видання (діапазон)");
            System.out.println("4. За ціною (діапазон)");
            System.out.println("5. За жанром");
            System.out.println("6. За типом об'єкта");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Оберіть критерій пошуку: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "0":
                    System.out.println("Повернення до головного меню.");
                    return;
                case "1": {
                    String fragment = readNonEmptyString(scanner, "Введіть назву або її частину: ");
                    printSearchResults(searchByTitle(books, fragment), "назва містить «" + fragment + "»");
                    break;
                }
                case "2": {
                    String fragment = readNonEmptyString(scanner, "Введіть ім'я автора або його частину: ");
                    printSearchResults(searchByAuthor(books, fragment), "автор містить «" + fragment + "»");
                    break;
                }
                case "3": {
                    int[] range = readIntRange(scanner, "рік видання");
                    printSearchResults(searchByYearRange(books, range[0], range[1]),
                            "рік видання від " + range[0] + " до " + range[1]);
                    break;
                }
                case "4": {
                    double[] range = readDoubleRange(scanner, "ціна");
                    printSearchResults(searchByPriceRange(books, range[0], range[1]),
                            String.format("ціна від %.2f до %.2f грн", range[0], range[1]));
                    break;
                }
                case "5": {
                    Genre genre = readGenre(scanner);
                    printSearchResults(searchByGenre(books, genre), "жанр «" + genre + "»");
                    break;
                }
                case "6": {
                    Class<? extends Book> type = readBookType(scanner);
                    printSearchResults(searchByType(books, type), "тип " + type.getSimpleName());
                    break;
                }
                default:
                    System.out.println("Помилка: невідомий критерій! Введіть число від 0 до 6.");
            }
        }
    }

    /**
     * Виводить результати пошуку або повідомлення про їх відсутність.
     *
     * @param found знайдені об'єкти
     * @param criterion опис критерію пошуку для заголовка
     */
    private static void printSearchResults(List<Book> found, String criterion) {
        if (found.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає умовам пошуку (" + criterion + ").");
            return;
        }
        System.out.println("=== Результати пошуку (" + criterion + "): знайдено " + found.size() + " ===");
        printNumbered(found);
    }

    /**
     * Зчитує діапазон цілих чисел; якщо початок більший за кінець, межі міняються місцями.
     *
     * @param scanner джерело введення
     * @param what назва величини для запрошення
     * @return масив із двох елементів: {початок, кінець}
     */
    private static int[] readIntRange(Scanner scanner, String what) {
        int from = readInt(scanner, "Введіть початок діапазону (" + what + "): ");
        int to = readInt(scanner, "Введіть кінець діапазону (" + what + "): ");
        if (from > to) {
            System.out.println("Початок більший за кінець — межі поміняно місцями.");
            return new int[] {to, from};
        }
        return new int[] {from, to};
    }

    /**
     * Зчитує діапазон дійсних чисел; якщо початок більший за кінець, межі міняються місцями.
     *
     * @param scanner джерело введення
     * @param what назва величини для запрошення
     * @return масив із двох елементів: {початок, кінець}
     */
    private static double[] readDoubleRange(Scanner scanner, String what) {
        double from = readDouble(scanner, "Введіть початок діапазону (" + what + "): ");
        double to = readDouble(scanner, "Введіть кінець діапазону (" + what + "): ");
        if (from > to) {
            System.out.println("Початок більший за кінець — межі поміняно місцями.");
            return new double[] {to, from};
        }
        return new double[] {from, to};
    }

    /**
     * Показує типи ієрархії та зчитує номер обраного типу.
     *
     * @param scanner джерело введення
     * @return клас обраного типу
     */
    private static Class<? extends Book> readBookType(Scanner scanner) {
        System.out.println("Типи об'єктів:");
        System.out.println("  1. Book (усі книги)");
        System.out.println("  2. EBook (електронні книги)");
        System.out.println("  3. PaperBook (паперові книги, разом із підручниками)");
        System.out.println("  4. AudioBook (аудіокниги)");
        System.out.println("  5. Textbook (підручники)");
        while (true) {
            int number = readInt(scanner, "Оберіть номер типу: ");
            switch (number) {
                case 1: return Book.class;
                case 2: return EBook.class;
                case 3: return PaperBook.class;
                case 4: return AudioBook.class;
                case 5: return Textbook.class;
                default: System.out.println("Помилка: номер типу має бути від 1 до 5!");
            }
        }
    }

    /**
     * Виводить інформаційну шапку програми (лише в драйвері).
     */
    private static void printHeader() {
        System.out.println("==============================================");
        System.out.println(" Практична робота №10 (Варіант 2)");
        System.out.println(" Пошук у колекціях");
        System.out.println(" Book -> EBook, PaperBook, AudioBook");
        System.out.println(" PaperBook -> Textbook");
        System.out.println(" Виконав: Бруяка Віталій, група ІН-42");
        System.out.println("==============================================");
    }

    /**
     * Пропонує обрати формат файлу даних: input.txt (основне завдання) або input.json (додаткове).
     * Порожнє введення означає вибір input.txt.
     *
     * @param scanner джерело введення
     * @return сховище для обраного файлу
     */
    private static BookStorage chooseStorage(Scanner scanner) {
        while (true) {
            System.out.println("\nОберіть файл даних:");
            System.out.println("1. " + TXT_FILE + " (текстовий формат)");
            System.out.println("2. " + JSON_FILE + " (формат JSON)");
            System.out.print("Ваш вибір [1]: ");
            String choice = scanner.nextLine().trim();
            if (choice.isEmpty() || choice.equals("1")) {
                return new TextFileStorage(Paths.get(TXT_FILE));
            }
            if (choice.equals("2")) {
                return new JsonFileStorage(Paths.get(JSON_FILE));
            }
            System.out.println("Помилка: введіть 1 або 2.");
        }
    }

    /**
     * Зчитує об'єкти з файлу й додає їх до колекції. Некоректні записи пропускаються з повідомленням.
     * Якщо файлу немає, колекція залишається порожньою.
     *
     * @param storage сховище
     * @param books колекція, до якої додаються об'єкти
     * @return {@code true}, якщо у файлі були помилки (тоді перед перезаписом буде зроблено резервну копію)
     */
    private static boolean loadBooks(BookStorage storage, List<Book> books) {
        Path path = storage.getPath();
        if (!Files.exists(path)) {
            System.out.println("Файл " + path + " не знайдено — колекція порожня."
                    + " Файл буде створено під час завершення роботи.");
            return false;
        }
        try {
            LoadResult result = storage.load();
            for (String error : result.errors()) {
                System.out.println("  Попередження: " + error);
            }
            books.addAll(result.books());
            System.out.println("Зчитано з файлу " + path + ": " + result.books().size() + " об'єкт(ів)"
                    + (result.hasErrors() ? ", пропущено некоректних записів: " + result.errors().size() : "") + ".");
            return result.hasErrors();
        } catch (IOException e) {
            System.out.println("Помилка читання файлу " + path + ": " + e.getMessage() + ". Колекція порожня.");
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println("Файл " + path + " пошкоджено: " + e.getMessage() + ". Колекція порожня.");
            return true;
        }
    }

    /**
     * Записує всю колекцію у файл під час завершення роботи. Якщо під час зчитування у файлі
     * були помилки, спершу зберігає його оригінал як резервну копію {@code *.bak}, щоб не втратити дані.
     *
     * @param storage сховище
     * @param books колекція книг
     * @param backupFirst чи робити резервну копію перед перезаписом
     */
    private static void saveBooks(BookStorage storage, List<Book> books, boolean backupFirst) {
        Path path = storage.getPath();
        try {
            if (backupFirst && Files.exists(path)) {
                Path backup = path.resolveSibling(path.getFileName() + ".bak");
                Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Оригінальний файл із помилками збережено як " + backup + ".");
            }
            storage.save(books);
            System.out.println("Збережено у файл " + path + ": " + books.size() + " об'єкт(ів).");
        } catch (IOException e) {
            System.out.println("Помилка запису файлу " + path + ": " + e.getMessage());
        }
    }

    /**
     * Підменю створення об'єкта: користувач обирає тип книги або повертається
     * до головного меню без створення об'єкта.
     *
     * @param scanner джерело введення
     * @param books список, до якого додається створений об'єкт
     */
    private static void createObjectMenu(Scanner scanner, List<Book> books) {
        while (true) {
            System.out.println("\n--- Створення нового об'єкта ---");
            System.out.println("1. Книга (Book)");
            System.out.println("2. Електронна книга (EBook)");
            System.out.println("3. Паперова книга (PaperBook)");
            System.out.println("4. Аудіокнига (AudioBook)");
            System.out.println("5. Підручник (Textbook)");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Оберіть тип об'єкта: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("Повернення до головного меню без створення об'єкта.");
                return;
            }
            if (!choice.matches("[1-5]")) {
                System.out.println("Помилка: невідомий тип! Введіть число від 0 до 5.");
                continue;
            }
            try {
                Book book = switch (choice) {
                    case "1" -> createBook(scanner);
                    case "2" -> createEBook(scanner);
                    case "3" -> createPaperBook(scanner);
                    case "4" -> createAudioBook(scanner);
                    default -> createTextbook(scanner);
                };
                books.add(book);
                System.out.println("Успішно додано: " + book);
            } catch (IllegalArgumentException e) {
                System.out.println("Помилка валідації даних: " + e.getMessage());
                System.out.println("Об'єкт не створено. Спробуйте ще раз через меню.");
            }
            return;
        }
    }

    /**
     * Зчитує поля, спільні для всіх видів книг.
     *
     * @param scanner джерело введення
     * @return введені дані базового класу
     */
    private static BookData readBookData(Scanner scanner) {
        String title = readNonEmptyString(scanner, "Введіть назву книги: ");
        String author = readNonEmptyString(scanner, "Введіть автора книги: ");
        int year = readInt(scanner, "Введіть рік видання (1450-2026): ");
        double price = readDouble(scanner, "Введіть ціну книги (через крапку): ");
        int pages = readInt(scanner, "Введіть кількість сторінок: ");
        Genre genre = readGenre(scanner);
        return new BookData(title, author, year, price, pages, genre);
    }

    /**
     * Інтерактивно створює книгу базового класу.
     *
     * @param scanner джерело введення
     * @return створена книга
     * @throws IllegalArgumentException якщо дані не пройшли валідацію
     */
    private static Book createBook(Scanner scanner) {
        System.out.println("\n--- Додавання книги ---");
        BookData d = readBookData(scanner);
        return new Book(d.title(), d.author(), d.year(), d.price(), d.pages(), d.genre());
    }

    /**
     * Інтерактивно створює електронну книгу.
     *
     * @param scanner джерело введення
     * @return створена електронна книга
     * @throws IllegalArgumentException якщо дані не пройшли валідацію
     */
    private static Book createEBook(Scanner scanner) {
        System.out.println("\n--- Додавання електронної книги ---");
        BookData d = readBookData(scanner);
        FileFormat format = readFileFormat(scanner);
        double size = readDouble(scanner, "Введіть розмір файлу в МБ (через крапку): ");
        return new EBook(d.title(), d.author(), d.year(), d.price(), d.pages(), d.genre(), format, size);
    }

    /**
     * Інтерактивно створює паперову книгу.
     *
     * @param scanner джерело введення
     * @return створена паперова книга
     * @throws IllegalArgumentException якщо дані не пройшли валідацію
     */
    private static Book createPaperBook(Scanner scanner) {
        System.out.println("\n--- Додавання паперової книги ---");
        BookData d = readBookData(scanner);
        CoverType cover = readCoverType(scanner);
        int weight = readInt(scanner, "Введіть вагу книги в грамах: ");
        return new PaperBook(d.title(), d.author(), d.year(), d.price(), d.pages(), d.genre(), cover, weight);
    }

    /**
     * Інтерактивно створює аудіокнигу.
     *
     * @param scanner джерело введення
     * @return створена аудіокнига
     * @throws IllegalArgumentException якщо дані не пройшли валідацію
     */
    private static Book createAudioBook(Scanner scanner) {
        System.out.println("\n--- Додавання аудіокниги ---");
        BookData d = readBookData(scanner);
        String narrator = readNonEmptyString(scanner, "Введіть диктора: ");
        int duration = readInt(scanner, "Введіть тривалість у хвилинах (1-6000): ");
        return new AudioBook(d.title(), d.author(), d.year(), d.price(), d.pages(), d.genre(),
                narrator, duration);
    }

    /**
     * Інтерактивно створює підручник.
     *
     * @param scanner джерело введення
     * @return створений підручник
     * @throws IllegalArgumentException якщо дані не пройшли валідацію
     */
    private static Book createTextbook(Scanner scanner) {
        System.out.println("\n--- Додавання підручника ---");
        BookData d = readBookData(scanner);
        CoverType cover = readCoverType(scanner);
        int weight = readInt(scanner, "Введіть вагу книги в грамах: ");
        String subject = readNonEmptyString(scanner, "Введіть навчальний предмет: ");
        int grade = readInt(scanner, "Введіть клас (1-12): ");
        return new Textbook(d.title(), d.author(), d.year(), d.price(), d.pages(), d.genre(),
                cover, weight, subject, grade);
    }

    /**
     * Виводить усі об'єкти списку через посилання на базовий тип {@link Book}.
     * Для кожного об'єкта викликаються перевизначені методи {@code getType()} і {@code toString()}
     * фактичного класу (поліморфізм). Наприкінці виводиться кількість об'єктів кожного типу.
     *
     * @param books список книг для виведення
     */
    private static void printAllBooks(List<Book> books) {
        System.out.println("\n=== Список об'єктів (" + books.size() + ") ===");
        if (books.isEmpty()) {
            System.out.println("Список порожній.");
            return;
        }
        printNumbered(books);
        Map<String, Integer> countByType = new LinkedHashMap<>();
        for (Book book : books) {
            countByType.merge(book.getType(), 1, Integer::sum);
        }
        System.out.println("Кількість за типами: " + countByType);
    }

    /**
     * Виводить пронумерований список об'єктів із назвою виду та повною інформацією
     * (поліморфні виклики {@code getType()} і {@code toString()}).
     *
     * @param books список для виведення
     */
    private static void printNumbered(List<Book> books) {
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            System.out.println((i + 1) + ". [" + book.getType() + "] " + book);
        }
    }

    /**
     * Перевіряє, чи містить текст заданий фрагмент без урахування регістру та крайніх пробілів.
     *
     * @param text текст, у якому шукаємо
     * @param fragment фрагмент для пошуку
     * @return {@code true}, якщо фрагмент входить у текст
     */
    private static boolean containsIgnoreCase(String text, String fragment) {
        return text.toLowerCase(Locale.ROOT).contains(fragment.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * Шукає книги, назва яких містить заданий фрагмент (без урахування регістру).
     * Колекція не змінюється: знайдені об'єкти додаються до нового списку.
     *
     * @param books колекція книг
     * @param fragment фрагмент назви
     * @return список знайдених книг (порожній, якщо збігів немає)
     */
    static List<Book> searchByTitle(List<Book> books, String fragment) {
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (containsIgnoreCase(book.getTitle(), fragment)) {
                result.add(book);
            }
        }
        return result;
    }

    /**
     * Шукає книги, ім'я автора яких містить заданий фрагмент (без урахування регістру).
     *
     * @param books колекція книг
     * @param fragment фрагмент імені автора
     * @return список знайдених книг (порожній, якщо збігів немає)
     */
    static List<Book> searchByAuthor(List<Book> books, String fragment) {
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (containsIgnoreCase(book.getAuthor(), fragment)) {
                result.add(book);
            }
        }
        return result;
    }

    /**
     * Шукає книги, видані в заданому діапазоні років (межі включно).
     *
     * @param books колекція книг
     * @param fromYear початковий рік
     * @param toYear кінцевий рік
     * @return список знайдених книг (порожній, якщо збігів немає)
     */
    static List<Book> searchByYearRange(List<Book> books, int fromYear, int toYear) {
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (book.getYear() >= fromYear && book.getYear() <= toYear) {
                result.add(book);
            }
        }
        return result;
    }

    /**
     * Шукає книги, ціна яких потрапляє в заданий діапазон (межі включно).
     *
     * @param books колекція книг
     * @param minPrice мінімальна ціна
     * @param maxPrice максимальна ціна
     * @return список знайдених книг (порожній, якщо збігів немає)
     */
    static List<Book> searchByPriceRange(List<Book> books, double minPrice, double maxPrice) {
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (book.getPrice() >= minPrice && book.getPrice() <= maxPrice) {
                result.add(book);
            }
        }
        return result;
    }

    /**
     * Шукає книги заданого жанру.
     *
     * @param books колекція книг
     * @param genre жанр
     * @return список знайдених книг (порожній, якщо збігів немає)
     */
    static List<Book> searchByGenre(List<Book> books, Genre genre) {
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (book.getGenre() == genre) {
                result.add(book);
            }
        }
        return result;
    }

    /**
     * Шукає об'єкти заданого класу ієрархії, враховуючи успадкування:
     * наприклад, пошук за {@link PaperBook} знаходить також підручники {@link Textbook},
     * а пошук за {@link Book} — усі об'єкти.
     *
     * @param books колекція книг
     * @param type клас, об'єкти якого шукаємо
     * @return список знайдених книг (порожній, якщо збігів немає)
     */
    static List<Book> searchByType(List<Book> books, Class<? extends Book> type) {
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (type.isInstance(book)) {
                result.add(book);
            }
        }
        return result;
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
