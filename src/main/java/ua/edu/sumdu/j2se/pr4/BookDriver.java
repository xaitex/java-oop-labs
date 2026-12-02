package ua.edu.sumdu.j2se.pr4;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Драйвер-клас із консольним меню для роботи з бібліотекою.
 * Ієрархія: {@link Book} -> {@link EBook}, {@link PaperBook}, {@link AudioBook};
 * {@link PaperBook} -> {@link Textbook}.
 * Книги всіх видів зберігаються в класі-контейнері {@link Library} (агрегація),
 * який містить список {@code ArrayList<LibraryItem>} з кількістю примірників кожної книги.
 * Під час запуску бібліотека заповнюється даними з файлу (input.txt або input.json)
 * через метод {@link Library#addNewBook(Book, int)}, а під час завершення роботи
 * її актуальний стан записується назад у той самий файл.
 * Практична робота №12: шлях до конфігураційного файлу бази даних (db.properties) передається
 * через аргументи командного рядка; кожна книга, створена через меню, додатково записується
 * в таблицю {@code books} бази даних класом {@link BookRepository}.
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
     * @param args аргументи командного рядка: args[0] - шлях до конфігураційного файлу бази даних
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, "UTF-8");
        scanner.useLocale(Locale.US);
        printHeader();
        BookRepository repository = openRepository(args);

        try {
            BookStorage storage = chooseStorage(scanner);
            LoadResult loaded = loadLibrary(storage);
            Library library = loaded.library();
            try {
                runMenu(scanner, library, repository);
            } catch (NoSuchElementException e) {
                System.out.println("\nВведення завершено - завершення роботи програми...");
            }
            saveLibrary(storage, library, loaded.hasErrors());
        } catch (NoSuchElementException e) {
            System.out.println("\nВведення завершено до вибору файлу - програму зупинено без змін у файлах.");
        }
        closeRepository(repository);
        scanner.close();
    }

    /**
     * Зчитує параметри підключення з файлу, шлях до якого переданий у args[0], і підключається до бази даних.
     * Якщо шлях не передано або підключитися не вдалося, програма працює далі без бази даних.
     *
     * @param args аргументи командного рядка
     * @return сховище в базі даних або null, якщо база даних недоступна
     */
    private static BookRepository openRepository(String[] args) {
        if (args.length == 0) {
            System.out.println("Шлях до конфігураційного файлу бази даних не передано (java ... BookDriver db.properties)"
                    + " - книги не зберігатимуться в базі даних.");
            return null;
        }
        Path configFile = Paths.get(args[0]);
        try {
            DatabaseConfig config = DatabaseConfig.load(configFile);
            BookRepository repository = new BookRepository(config);
            System.out.println("Підключено до бази даних: " + config.url() + " (користувач " + config.user()
                    + ", записів у таблиці books: " + repository.count() + ").");
            return repository;
        } catch (IOException e) {
            System.out.println("Не вдалося прочитати конфігураційний файл '" + configFile + "': " + e);
        } catch (IllegalArgumentException e) {
            System.out.println("Некоректний конфігураційний файл '" + configFile + "': " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Помилка підключення до бази даних: " + e.getMessage()
                    + " (SQLState " + e.getSQLState() + ").");
        }
        System.out.println("Програма працюватиме без бази даних.");
        return null;
    }

    /**
     * Записує створену книгу в базу даних (якщо підключення є) і повідомляє результат.
     *
     * @param repository сховище в базі даних або null
     * @param book       створена книга
     * @param quantity   кількість доданих примірників
     */
    private static void saveToDatabase(BookRepository repository, Book book, int quantity) {
        if (repository == null) {
            return;
        }
        try {
            long id = repository.insert(book, quantity);
            System.out.println("Запис збережено в базі даних: таблиця books, id = " + id + ", type = "
                    + book.getClass().getSimpleName() + ".");
        } catch (SQLException e) {
            System.out.println("Помилка запису в базу даних: " + e.getMessage() + " (SQLState " + e.getSQLState()
                    + "). Книгу додано лише до бібліотеки.");
        }
    }

    /**
     * Закриває підключення до бази даних.
     *
     * @param repository сховище в базі даних або null
     */
    private static void closeRepository(BookRepository repository) {
        if (repository == null) {
            return;
        }
        try {
            repository.close();
            System.out.println("Підключення до бази даних закрито.");
        } catch (SQLException e) {
            System.out.println("Помилка під час закриття підключення до бази даних: " + e.getMessage());
        }
    }

    /**
     * Головний цикл консольного меню.
     *
     * @param scanner джерело введення
     * @param library бібліотека
     * @param repository сховище в базі даних або null
     * @throws NoSuchElementException якщо введення закінчилося (кінець потоку)
     */
    private static void runMenu(Scanner scanner, Library library, BookRepository repository) {
        boolean running = true;
        while (running) {
            System.out.println("\n=== ГОЛОВНЕ МЕНЮ ===");
            System.out.println("1. Пошук книги");
            System.out.println("2. Додати книгу до бібліотеки");
            System.out.println("3. Вивести інформацію про бібліотеку та всі книги");
            System.out.println("4. Завершити роботу програми (зі збереженням у файл)");
            System.out.print("Ваш вибір: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    searchMenu(scanner, library);
                    break;
                case "2":
                    addBookMenu(scanner, library, repository);
                    break;
                case "3":
                    printAllBooks(library);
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
     * Пошук виконують методи класу {@link Library}, які лише читають фонд і повертають новий список.
     *
     * @param scanner джерело введення
     * @param library бібліотека
     */
    private static void searchMenu(Scanner scanner, Library library) {
        while (true) {
            System.out.println("\n--- Пошук книги ---");
            System.out.println("1. За назвою (частина назви)");
            System.out.println("2. За автором (частина імені)");
            System.out.println("3. За роком видання (діапазон)");
            System.out.println("4. За ціною (діапазон)");
            System.out.println("5. За жанром");
            System.out.println("6. За видом книги (типом об'єкта)");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Оберіть критерій пошуку: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "0":
                    System.out.println("Повернення до головного меню.");
                    return;
                case "1": {
                    String fragment = readNonEmptyString(scanner, "Введіть назву або її частину: ");
                    printSearchResults(library.searchByTitle(fragment), "назва містить «" + fragment + "»");
                    break;
                }
                case "2": {
                    String fragment = readNonEmptyString(scanner, "Введіть ім'я автора або його частину: ");
                    printSearchResults(library.searchByAuthor(fragment), "автор містить «" + fragment + "»");
                    break;
                }
                case "3": {
                    int[] range = readIntRange(scanner, "рік видання");
                    printSearchResults(library.searchByYearRange(range[0], range[1]),
                            "рік видання від " + range[0] + " до " + range[1]);
                    break;
                }
                case "4": {
                    double[] range = readDoubleRange(scanner, "ціна");
                    printSearchResults(library.searchByPriceRange(range[0], range[1]),
                            String.format("ціна від %.2f до %.2f грн", range[0], range[1]));
                    break;
                }
                case "5": {
                    Genre genre = readGenre(scanner);
                    printSearchResults(library.searchByGenre(genre), "жанр «" + genre + "»");
                    break;
                }
                case "6": {
                    Class<? extends Book> type = readBookType(scanner);
                    printSearchResults(library.searchByType(type), "тип " + type.getSimpleName());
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
     * @param found знайдені позиції фонду
     * @param criterion опис критерію пошуку для заголовка
     */
    private static void printSearchResults(List<LibraryItem> found, String criterion) {
        if (found.isEmpty()) {
            System.out.println("Жодна книга не відповідає умовам пошуку (" + criterion + ").");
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
        System.out.println(" Практична робота №12 (Варіант 2)");
        System.out.println(" Збереження даних у базі даних (JDBC)");
        System.out.println(" Library -> ArrayList<LibraryItem>, таблиця books (MySQL)");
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
     * Зчитує бібліотеку з файлу: дані бібліотеки та книги з кількістю примірників
     * (книги додаються методом {@link Library#addNewBook(Book, int)}). Некоректні записи пропускаються
     * з повідомленням. Якщо файлу немає або його не вдалося прочитати, створюється порожня бібліотека
     * з назвою та адресою за замовчуванням.
     *
     * @param storage сховище
     * @return бібліотека та повідомлення про помилки (якщо вони є, перед перезаписом буде зроблено резервну копію)
     */
    private static LoadResult loadLibrary(BookStorage storage) {
        Path path = storage.getPath();
        if (!Files.exists(path)) {
            System.out.println("Файл " + path + " не знайдено - бібліотека порожня."
                    + " Файл буде створено під час завершення роботи.");
            return new LoadResult(Library.createDefault(), new ArrayList<>());
        }
        List<String> fatal = new ArrayList<>();
        try {
            LoadResult result = storage.load();
            for (String error : result.errors()) {
                System.out.println("  Попередження: " + error);
            }
            Library library = result.library();
            System.out.println("Зчитано з файлу " + path + ": бібліотека «" + library.getName() + "», "
                    + library.size() + " книг(и), " + library.getTotalCopies() + " примірник(ів)"
                    + (result.hasErrors() ? ", пропущено некоректних записів: " + result.errors().size() : "") + ".");
            return result;
        } catch (IOException e) {
            System.out.println("Помилка читання файлу " + path + ": " + e.getMessage() + ". Бібліотека порожня.");
            fatal.add(e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Файл " + path + " пошкоджено: " + e.getMessage() + ". Бібліотека порожня.");
            fatal.add(e.getMessage());
        }
        return new LoadResult(Library.createDefault(), fatal);
    }

    /**
     * Записує бібліотеку у файл під час завершення роботи. Якщо під час зчитування у файлі
     * були помилки, спершу зберігає його оригінал як резервну копію {@code *.bak}, щоб не втратити дані.
     *
     * @param storage сховище
     * @param library бібліотека
     * @param backupFirst чи робити резервну копію перед перезаписом
     */
    private static void saveLibrary(BookStorage storage, Library library, boolean backupFirst) {
        Path path = storage.getPath();
        try {
            if (backupFirst && Files.exists(path)) {
                Path backup = path.resolveSibling(path.getFileName() + ".bak");
                Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Оригінальний файл із помилками збережено як " + backup + ".");
            }
            storage.save(library);
            System.out.println("Збережено у файл " + path + ": " + library.size() + " книг(и), "
                    + library.getTotalCopies() + " примірник(ів).");
        } catch (IOException e) {
            System.out.println("Помилка запису файлу " + path + ": " + e.getMessage());
        }
    }

    /**
     * Підменю додавання книги: користувач обирає вид книги, вводить її дані та кількість примірників
     * або повертається до головного меню без додавання. Книга додається методом
     * {@link Library#addNewBook(Book, int)}: якщо така книга вже є, збільшується кількість примірників.
     *
     * @param scanner джерело введення
     * @param library бібліотека
     * @param repository сховище в базі даних або null (тоді книга в базу даних не записується)
     */
    private static void addBookMenu(Scanner scanner, Library library, BookRepository repository) {
        while (true) {
            System.out.println("\n--- Додавання книги до бібліотеки ---");
            System.out.println("1. Книга (Book)");
            System.out.println("2. Електронна книга (EBook)");
            System.out.println("3. Паперова книга (PaperBook)");
            System.out.println("4. Аудіокнига (AudioBook)");
            System.out.println("5. Підручник (Textbook)");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Оберіть вид книги: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("Повернення до головного меню без додавання книги.");
                return;
            }
            if (!choice.matches("[1-5]")) {
                System.out.println("Помилка: невідомий вид! Введіть число від 0 до 5.");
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
                int quantity = readInt(scanner, "Введіть кількість примірників (1-" + Library.MAX_QUANTITY + "): ");
                int total = library.addNewBook(book, quantity);
                if (total == quantity) {
                    System.out.println("Додано нову книгу: " + book + ", примірників: " + total);
                } else {
                    System.out.println("Така книга вже є в бібліотеці - кількість примірників збільшено на "
                            + quantity + " (тепер " + total + ").");
                }
                saveToDatabase(repository, book, quantity);
            } catch (IllegalArgumentException e) {
                System.out.println("Помилка валідації даних: " + e.getMessage());
                System.out.println("Книгу не додано. Спробуйте ще раз через меню.");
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
     * Виводить інформацію про бібліотеку та всі позиції її фонду.
     * Для кожної книги викликаються перевизначені методи {@code getType()} і {@code toString()}
     * фактичного класу (поліморфізм). Наприкінці виводиться кількість різних книг,
     * загальна кількість примірників і кількість примірників за видами книг.
     *
     * @param library бібліотека
     */
    private static void printAllBooks(Library library) {
        System.out.println("\n=== Бібліотека «" + library.getName() + "», адреса: " + library.getAddress() + " ===");
        if (library.isEmpty()) {
            System.out.println("У бібліотеці немає жодної книги.");
            return;
        }
        printNumbered(library.getItems());
        System.out.println("Різних книг: " + library.size() + ", усього примірників: " + library.getTotalCopies());
        System.out.println("Примірників за видами: " + library.countCopiesByType());
    }

    /**
     * Виводить пронумерований список позицій фонду: вид книги, повна інформація та кількість примірників.
     *
     * @param items позиції для виведення
     */
    private static void printNumbered(List<LibraryItem> items) {
        for (int i = 0; i < items.size(); i++) {
            LibraryItem item = items.get(i);
            System.out.println((i + 1) + ". [" + item.getBook().getType() + "] " + item);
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
