package ua.edu.sumdu.j2se.pr4;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Драйвер-клас із консольним меню для роботи з бібліотекою.
 * Ієрархія: абстрактний {@link Book} -> {@link EBook}, {@link PaperBook}, {@link AudioBook};
 * {@link PaperBook} -> {@link Textbook}. Клас {@link Book} реалізує {@link Comparable},
 * а альтернативні критерії сортування задано лямбда-виразами, що реалізують
 * {@link Comparator} (див. {@link BookComparators}); пункт меню 6 відкриває підменю вибору критерію.
 * Книги всіх видів зберігаються в класі-контейнері {@link Library} (агрегація),
 * який містить список {@code ArrayList<LibraryItem>} з кількістю примірників кожної книги.
 * Під час запуску бібліотека заповнюється даними з файлу (input.txt або input.json)
 * через метод {@link Library#addNewBook(Book, int)}, а під час завершення роботи
 * її актуальний стан записується назад у той самий файл.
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

        try {
            BookStorage storage = chooseStorage(scanner);
            LoadResult loaded = loadLibrary(storage);
            Library library = loaded.library();
            try {
                runMenu(scanner, library);
            } catch (NoSuchElementException e) {
                System.out.println("\nВведення завершено - завершення роботи програми...");
            }
            saveLibrary(storage, library, loaded.hasErrors());
        } catch (NoSuchElementException e) {
            System.out.println("\nВведення завершено до вибору файлу - програму зупинено без змін у файлах.");
        }
        scanner.close();
    }

    /**
     * Головний цикл консольного меню. Кожен пункт сам перехоплює власні винятки й виводить
     * зрозуміле повідомлення; додатковий блок {@code catch} навколо вибору пункту гарантує,
     * що будь-який непередбачений {@link LibraryException} чи {@link IllegalArgumentException}
     * не завершить програму, а користувач повернеться до головного меню.
     *
     * @param scanner джерело введення
     * @param library бібліотека
     * @throws NoSuchElementException якщо введення закінчилося (кінець потоку)
     */
    private static void runMenu(Scanner scanner, Library library) {
        boolean running = true;
        while (running) {
            System.out.println("\n=== ГОЛОВНЕ МЕНЮ ===");
            System.out.println("1. Пошук книги");
            System.out.println("2. Додати книгу до бібліотеки");
            System.out.println("3. Модифікувати книгу");
            System.out.println("4. Видалити книгу");
            System.out.println("5. Вивести інформацію про бібліотеку та всі книги");
            System.out.println("6. Вивести відсортовану інформацію про всі книги");
            System.out.println("7. Завершити роботу програми (зі збереженням у файл)");
            System.out.print("Ваш вибір: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        searchMenu(scanner, library);
                        break;
                    case "2":
                        addBookMenu(scanner, library);
                        break;
                    case "3":
                        modifyBookMenu(scanner, library);
                        break;
                    case "4":
                        deleteBookMenu(scanner, library);
                        break;
                    case "5":
                        printAllBooks(library);
                        break;
                    case "6":
                        sortMenu(scanner, library);
                        break;
                    case "7":
                        System.out.println("Завершення роботи програми...");
                        running = false;
                        break;
                    default:
                        System.out.println("Помилка: невідомий пункт меню! Введіть число від 1 до 7.");
                }
            } catch (LibraryException | IllegalArgumentException e) {
                // запасний обробник: будь-яка помилка операції не завершує програму
                System.out.println("Помилка: " + e.getMessage() + " Повернення до головного меню.");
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
            System.out.println("7. За UUID (унікальним ідентифікатором)");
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
                case "7":
                    searchByUuid(scanner, library);
                    break;
                default:
                    System.out.println("Помилка: невідомий критерій! Введіть число від 0 до 7.");
            }
        }
    }

    /**
     * Пошук за UUID: зчитує рядок, перетворює його на {@link java.util.UUID} ({@link UuidParser})
     * і шукає книгу методом {@link Library#getByUuid(java.util.UUID)}. Виводить повну інформацію
     * про знайдену книгу або, якщо виникає {@link BookNotFoundException}, повідомлення «не знайдено». Некоректний формат UUID не завершує програму:
     * виводиться повідомлення про помилку, і користувач повертається до підменю пошуку.
     *
     * @param scanner джерело введення
     * @param library бібліотека
     */
    private static void searchByUuid(Scanner scanner, Library library) {
        System.out.print("Введіть UUID книги: ");
        String text = scanner.nextLine();
        try {
            LibraryItem item = library.getByUuid(UuidParser.parse(text));
            System.out.println("Знайдено книгу [" + item.getBook().getType() + "]:");
            System.out.println(item);
        } catch (BookNotFoundException e) {
            System.out.println(e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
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
        System.out.println("  1. Book (усі книги - абстрактний базовий клас)");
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
        System.out.println(" Практична робота №18 (Варіант 2)");
        System.out.println(" Власні винятки (custom exceptions) та їх обробка");
        System.out.println(" Library -> ArrayList<LibraryItem> (книга + кількість)");
        System.out.println(" abstract Book implements Comparable<Book>, Identifiable (UUID)");
        System.out.println(" Comparator<Book>: 5 лямбда-виразів (пункт меню 6)");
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
     */
    private static void addBookMenu(Scanner scanner, Library library) {
        while (true) {
            System.out.println("\n--- Додавання книги до бібліотеки ---");
            System.out.println("1. Електронна книга (EBook)");
            System.out.println("2. Паперова книга (PaperBook)");
            System.out.println("3. Аудіокнига (AudioBook)");
            System.out.println("4. Підручник (Textbook)");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Оберіть вид книги: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("Повернення до головного меню без додавання книги.");
                return;
            }
            if (!choice.matches("[1-4]")) {
                System.out.println("Помилка: невідомий вид! Введіть число від 0 до 4.");
                continue;
            }
            try {
                Book book = switch (choice) {
                    case "1" -> createEBook(scanner);
                    case "2" -> createPaperBook(scanner);
                    case "3" -> createAudioBook(scanner);
                    default -> createTextbook(scanner);
                };
                int quantity = readInt(scanner, "Введіть кількість примірників (1-" + Library.MAX_QUANTITY + "): ");
                int total = library.addNewBook(book, quantity);
                if (total == quantity) {
                    System.out.println("Додано нову книгу: " + book + ", примірників: " + total);
                    System.out.println("UUID нової книги: " + book.getUuid());
                } else {
                    System.out.println("Така книга вже є в бібліотеці - кількість примірників збільшено на "
                            + quantity + " (тепер " + total + ").");
                }
            } catch (InvalidFieldValueException e) {
                System.out.println("Помилка валідації даних (поле «" + e.getFieldLabel() + "», значення "
                        + e.getValue() + "): " + e.getMessage());
                System.out.println("Книгу не додано. Спробуйте ще раз через меню.");
            } catch (DuplicateBookException e) {
                System.out.println("Помилка: " + e.getMessage());
                System.out.println("Книгу не додано.");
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
     * Пункт меню 3: модифікація книги. Користувач обирає книгу (номер у списку або UUID), атрибут
     * і вводить нове значення. Копію книги з новим значенням створює {@link BookFactory#withField},
     * а заміну у фонді виконує метод агрегуючого класу {@link Library#update(Book, Book)};
     * кількість примірників змінює {@link Library#updateQuantity(Book, int)}. Власні винятки
     * {@link InvalidFieldValueException}, {@link BookNotFoundException} і {@link DuplicateBookException}
     * перехоплюються: книга не змінюється, виводиться повідомлення, користувач повертається до меню.
     *
     * @param scanner джерело введення
     * @param library бібліотека
     */
    private static void modifyBookMenu(Scanner scanner, Library library) {
        System.out.println("\n--- Модифікація книги ---");
        if (library.isEmpty()) {
            System.out.println("У бібліотеці немає жодної книги - модифікувати нічого.");
            return;
        }
        LibraryItem item = chooseItem(scanner, library);
        if (item == null) {
            System.out.println("Модифікацію скасовано.");
            return;
        }
        Book book = item.getBook();
        System.out.println("Обрано: [" + book.getType() + "] " + item);
        List<String> fields = BookFactory.editableFields(book.getClass().getSimpleName());
        Map<String, Object> current = book.toFieldMap();
        System.out.println("Оберіть атрибут для зміни:");
        for (int i = 0; i < fields.size(); i++) {
            String field = fields.get(i);
            System.out.println((i + 1) + ". " + BookFactory.fieldLabel(field) + " (зараз: "
                    + displayValue(field, current.get(field)) + ")");
        }
        int quantityChoice = fields.size() + 1;
        System.out.println(quantityChoice + ". Кількість примірників (зараз: " + item.getQuantity() + ")");
        System.out.println("0. Скасувати");
        int choice = readIntInRange(scanner, "Ваш вибір: ", 0, quantityChoice);
        if (choice == 0) {
            System.out.println("Модифікацію скасовано.");
            return;
        }
        try {
            if (choice == quantityChoice) {
                int quantity = readInt(scanner, "Нова кількість примірників (1-" + Library.MAX_QUANTITY + "): ");
                int old = item.getQuantity();
                library.updateQuantity(book, quantity);
                System.out.println("Кількість примірників змінено: " + old + " -> " + quantity + ".");
                return;
            }
            String field = fields.get(choice - 1);
            String value = readNewValue(scanner, field);
            Book updated = BookFactory.withField(book, field, value);
            library.update(book, updated);
            System.out.println("Книгу оновлено: «" + BookFactory.fieldLabel(field) + "»: "
                    + displayValue(field, current.get(field)) + " -> "
                    + displayValue(field, updated.toFieldMap().get(field)));
            System.out.println("Тепер: [" + updated.getType() + "] " + updated + ", примірників: "
                    + library.getQuantity(updated));
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка: " + BookFactory.withLabels(e.getMessage()) + " (поле «"
                    + e.getFieldLabel() + "», значення " + e.getValue() + ")");
            System.out.println("Книгу не змінено.");
        } catch (BookNotFoundException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Книгу не змінено - можливо, її вже видалено.");
        } catch (DuplicateBookException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Книгу не змінено.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + BookFactory.withLabels(e.getMessage()));
            System.out.println("Книгу не змінено.");
        }
    }

    /**
     * Пункт меню 4: видалення книги. Користувач обирає книгу (номер у списку або UUID) і підтверджує дію;
     * видалення виконує метод агрегуючого класу {@link Library#delete(Book)}; виняток
     * {@link BookNotFoundException} перехоплюється.
     *
     * @param scanner джерело введення
     * @param library бібліотека
     */
    private static void deleteBookMenu(Scanner scanner, Library library) {
        System.out.println("\n--- Видалення книги ---");
        if (library.isEmpty()) {
            System.out.println("У бібліотеці немає жодної книги - видаляти нічого.");
            return;
        }
        LibraryItem item = chooseItem(scanner, library);
        if (item == null) {
            System.out.println("Видалення скасовано.");
            return;
        }
        Book book = item.getBook();
        System.out.println("Обрано: [" + book.getType() + "] " + item);
        System.out.print("Видалити цю книгу разом з усіма примірниками (" + item.getQuantity()
                + ")? Введіть «так» для підтвердження: ");
        String answer = scanner.nextLine().trim().toLowerCase(Locale.ROOT);
        if (!answer.equals("так") && !answer.equals("т") && !answer.equals("yes") && !answer.equals("y")) {
            System.out.println("Видалення скасовано - книгу залишено в бібліотеці.");
            return;
        }
        try {
            library.delete(book);
            System.out.println("Книгу видалено: " + book.toShortString());
            System.out.println("У бібліотеці залишилось книг: " + library.size() + ", примірників: "
                    + library.getTotalCopies() + ".");
        } catch (BookNotFoundException e) {
            System.out.println("Помилка: " + e.getMessage() + " Нічого не видалено.");
        }
    }

    /**
     * Показує короткий список книг і дає обрати одну з них за номером або за UUID.
     * Некоректний номер, неіснуючий UUID чи некоректний формат UUID дають повідомлення
     * та повторний запит; 0 скасовує вибір.
     *
     * @param scanner джерело введення
     * @param library бібліотека (не порожня)
     * @return обрана позиція фонду або {@code null}, якщо користувач скасував вибір
     */
    private static LibraryItem chooseItem(Scanner scanner, Library library) {
        List<LibraryItem> items = library.getItems();
        for (int i = 0; i < items.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + items.get(i).getBook().toShortString()
                    + ", примірників: " + items.get(i).getQuantity());
        }
        while (true) {
            System.out.print("Введіть номер книги (1-" + items.size() + "), її UUID або 0 для скасування: ");
            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                return null;
            }
            try {
                int number = Integer.parseInt(input);
                if (number >= 1 && number <= items.size()) {
                    return items.get(number - 1);
                }
                System.out.println("Помилка: книги з номером " + number + " немає (допустимо 1-" + items.size() + ").");
                continue;
            } catch (NumberFormatException e) {
                // не число - пробуємо як UUID
            }
            try {
                return library.getByUuid(UuidParser.parse(input));
            } catch (BookNotFoundException e) {
                System.out.println("Помилка: " + e.getMessage() + " Спробуйте ще раз.");
            } catch (IllegalArgumentException e) {
                System.out.println("Помилка: " + e.getMessage());
            }
        }
    }

    /**
     * Зчитує нове значення атрибута: для перерахувань - вибір зі списку, для інших полів - непорожній рядок
     * (перевірку числа та обмежень виконує {@link BookFactory#withField}).
     *
     * @param scanner джерело введення
     * @param field назва поля
     * @return текстове значення (для перерахувань - назва константи)
     */
    private static String readNewValue(Scanner scanner, String field) {
        switch (field) {
            case "genre":
                return readGenre(scanner).name();
            case "fileFormat":
                return readFileFormat(scanner).name();
            case "coverType":
                return readCoverType(scanner).name();
            default:
                return readNonEmptyString(scanner, "Нове значення («" + BookFactory.fieldLabel(field) + "»): ");
        }
    }

    /**
     * Повертає значення поля у зручному для читання вигляді (перерахування - українською назвою).
     *
     * @param field назва поля
     * @param value значення з {@link Book#toFieldMap()}
     * @return текст значення
     */
    private static String displayValue(String field, Object value) {
        String text = String.valueOf(value);
        switch (field) {
            case "genre":
                return Genre.valueOf(text).toString();
            case "coverType":
                return CoverType.valueOf(text).toString();
            default:
                return text;
        }
    }

    /**
     * Зчитує ціле число в заданих межах, повторюючи запит при помилці.
     *
     * @param scanner джерело введення
     * @param prompt запрошення до введення
     * @param min мінімальне значення
     * @param max максимальне значення
     * @return введене число
     */
    private static int readIntInRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Помилка: введіть число від " + min + " до " + max + "!");
        }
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
     * Пункт меню 6: підменю вибору критерію сортування. Кожному пункту відповідає лямбда-вираз,
     * що реалізує {@link Comparator} (див. {@link BookComparators}). Після виведення
     * відсортованого списку підменю показується знову, щоб можна було порівняти кілька критеріїв поспіль;
     * пункт 0 повертає до головного меню. Некоректне введення не завершує програму.
     *
     * @param scanner джерело введення
     * @param library бібліотека
     * @throws NoSuchElementException якщо введення закінчилося (кінець потоку)
     */
    private static void sortMenu(Scanner scanner, Library library) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n--- Сортування книг ---");
            System.out.println("Оберіть критерій сортування:");
            System.out.println("1. За назвою (А-Я)");
            System.out.println("2. За автором (А-Я)");
            System.out.println("3. За роком видання (спочатку найновіші)");
            System.out.println("4. За ціною (від найдешевшої)");
            System.out.println("5. За видом книги (А-Я)");
            System.out.println("0. Повернутися в головне меню");
            System.out.print("Ваш вибір: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    printSortedBooks(library, BookComparators.BY_TITLE, "за назвою (А-Я)");
                    break;
                case "2":
                    printSortedBooks(library, BookComparators.BY_AUTHOR, "за автором (А-Я)");
                    break;
                case "3":
                    printSortedBooks(library, BookComparators.BY_YEAR_DESC,
                            "за роком видання (спочатку найновіші)");
                    break;
                case "4":
                    printSortedBooks(library, BookComparators.BY_PRICE_ASC, "за ціною (від найдешевшої)");
                    break;
                case "5":
                    printSortedBooks(library, BookComparators.BY_TYPE, "за видом книги (А-Я)");
                    break;
                case "0":
                    inMenu = false;
                    break;
                default:
                    System.out.println("Помилка: невідомий критерій сортування! Введіть число від 0 до 5.");
            }
        }
    }

    /**
     * Отримує список усіх книг, відсортований за заданим критерієм
     * (метод {@link Library#getSortedBooks(Comparator)}), і виводить його.
     * Фонд бібліотеки при цьому не змінюється.
     *
     * @param library     бібліотека
     * @param comparator  критерій сортування (лямбда-вираз з {@link BookComparators})
     * @param description опис критерію для заголовка
     */
    private static void printSortedBooks(Library library, Comparator<Book> comparator,
                                         String description) {
        System.out.println("\n=== Книги бібліотеки «" + library.getName() + "», відсортовані " + description + " ===");
        List<Book> sorted = library.getSortedBooks(comparator);
        if (sorted.isEmpty()) {
            System.out.println("У бібліотеці немає жодної книги - сортувати нічого.");
            return;
        }
        for (int i = 0; i < sorted.size(); i++) {
            Book book = sorted.get(i);
            System.out.println((i + 1) + ". [" + book.getType() + "] " + book + ", примірників: "
                    + library.getQuantity(book));
        }
        System.out.println("Відсортовано книг: " + sorted.size() + " (порядок у бібліотеці не змінено).");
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
