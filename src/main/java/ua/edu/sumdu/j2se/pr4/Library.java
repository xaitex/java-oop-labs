package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Бібліотека - клас-контейнер, що володіє колекцією книг (агрегація).
 * Фонд зберігається у списку {@code ArrayList<LibraryItem>}: кожна позиція містить книгу
 * та кількість її примірників. Однакові книги (за {@link Book#equals(Object)}) не дублюються -
 * під час повторного додавання збільшується кількість примірників наявної позиції.
 */
public class Library {

    /** Максимальна кількість примірників однієї книги. */
    public static final int MAX_QUANTITY = 100000;
    /** Назва бібліотеки за замовчуванням (якщо у файлі її не задано). */
    public static final String DEFAULT_NAME = "Бібліотека";
    /** Адреса бібліотеки за замовчуванням (якщо у файлі її не задано). */
    public static final String DEFAULT_ADDRESS = "адресу не вказано";

    private String name;
    private String address;
    private final ArrayList<LibraryItem> items = new ArrayList<>();

    /**
     * Створює порожню бібліотеку.
     *
     * @param name назва бібліотеки (не порожня)
     * @param address адреса бібліотеки (не порожня)
     * @throws IllegalArgumentException якщо назва або адреса порожні
     */
    public Library(String name, String address) {
        setName(name);
        setAddress(address);
    }

    /**
     * Створює порожню бібліотеку з назвою та адресою за замовчуванням.
     *
     * @return нова порожня бібліотека
     */
    public static Library createDefault() {
        return new Library(DEFAULT_NAME, DEFAULT_ADDRESS);
    }

    /**
     * Повертає назву бібліотеки.
     *
     * @return назва
     */
    public String getName() {
        return name;
    }

    /**
     * Встановлює назву бібліотеки.
     *
     * @param name назва (не null і не порожня)
     * @throws IllegalArgumentException якщо назва порожня
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва бібліотеки не може бути порожньою!");
        }
        this.name = name.trim();
    }

    /**
     * Повертає адресу бібліотеки.
     *
     * @return адреса
     */
    public String getAddress() {
        return address;
    }

    /**
     * Встановлює адресу бібліотеки.
     *
     * @param address адреса (не null і не порожня)
     * @throws IllegalArgumentException якщо адреса порожня
     */
    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Адреса бібліотеки не може бути порожньою!");
        }
        this.address = address.trim();
    }

    /**
     * Додає книгу до фонду. Якщо така сама книга вже є (порівняння через {@code equals}),
     * збільшує кількість її примірників, інакше додає нову позицію в кінець списку.
     * UUID у бібліотеці унікальні: іншу книгу з UUID, який уже використовується, додати не можна.
     *
     * @param bk книга (не null)
     * @param quantity кількість примірників, що додаються (більше 0)
     * @return кількість примірників цієї книги після додавання
     * @throws IllegalArgumentException якщо книга null
     * @throws InvalidFieldValueException якщо кількість не додатна або загальна кількість перевищить
     *                                    {@link #MAX_QUANTITY}
     * @throws DuplicateBookException якщо UUID уже зайнятий іншою книгою
     */
    public int addNewBook(Book bk, int quantity) {
        if (bk == null) {
            throw new IllegalArgumentException("Книга не може бути null!");
        }
        if (quantity <= 0) {
            throw new InvalidFieldValueException("quantity", quantity, "Кількість примірників має бути більшою за 0!");
        }
        LibraryItem existing = findItem(bk);
        if (existing == null && findByUuid(bk.getUuid()) != null) {
            throw new DuplicateBookException(bk.getUuid(), "Книга з UUID " + bk.getUuid()
                    + " вже є в бібліотеці (інша книга з таким самим ідентифікатором)!");
        }
        int current = existing == null ? 0 : existing.getQuantity();
        if (quantity > MAX_QUANTITY - current) {
            throw new InvalidFieldValueException("quantity", quantity,
                    "Кількість примірників однієї книги не може перевищувати " + MAX_QUANTITY + "!");
        }
        if (existing == null) {
            items.add(new LibraryItem(bk, quantity));
            return quantity;
        }
        existing.addQuantity(quantity);
        return existing.getQuantity();
    }

    /**
     * Модифікує книгу у фонді: знаходить позицію з книгою, що дорівнює {@code existingBook}
     * (порівняння через {@code equals}), і замінює її книгою {@code newBook} з новими даними.
     * Кількість примірників і UUID позиції зберігаються: нова книга отримує UUID книги, яку вона замінює,
     * тому ідентифікатор запису не змінюється. Колекція змінюється лише цим методом, а не з драйвера.
     * З практичної №18 відсутність книги повідомляється власним винятком {@link BookNotFoundException}
     * (замість повернення {@code false}), тому помилку неможливо непомітно проігнорувати.
     *
     * @param existingBook книга, яку треба змінити (не null)
     * @param newBook книга з новими даними (не null)
     * @return {@code true} - книгу знайдено й оновлено
     * @throws IllegalArgumentException якщо аргумент дорівнює null
     * @throws BookNotFoundException якщо книги {@code existingBook} у фонді немає (зокрема, фонд порожній)
     * @throws DuplicateBookException якщо книга з такими самими даними, як {@code newBook},
     *                                уже є в іншій позиції фонду
     */
    public boolean update(Book existingBook, Book newBook) {
        if (existingBook == null || newBook == null) {
            throw new IllegalArgumentException("Книга для модифікації та нові дані не можуть бути null!");
        }
        LibraryItem item = findItem(existingBook);
        if (item == null) {
            throw new BookNotFoundException(existingBook);
        }
        LibraryItem same = findItem(newBook);
        if (same != null && same != item) {
            throw new DuplicateBookException(same.getUuid(), "Книга з такими даними вже є в бібліотеці (UUID "
                    + same.getUuid() + ") - дві однакові позиції неможливі, зміну не виконано.");
        }
        newBook.restoreUuid(item.getUuid());
        item.setBook(newBook);
        return true;
    }

    /**
     * Змінює кількість примірників книги у фонді.
     *
     * @param existingBook книга (не null)
     * @param quantity нова кількість примірників (від 1 до {@link #MAX_QUANTITY})
     * @return {@code true} - книгу знайдено й кількість змінено
     * @throws IllegalArgumentException якщо книга null
     * @throws InvalidFieldValueException якщо кількість поза допустимими межами
     * @throws BookNotFoundException якщо книги у фонді немає
     */
    public boolean updateQuantity(Book existingBook, int quantity) {
        if (existingBook == null) {
            throw new IllegalArgumentException("Книга не може бути null!");
        }
        if (quantity <= 0 || quantity > MAX_QUANTITY) {
            throw new InvalidFieldValueException("quantity", quantity,
                    "Кількість примірників має бути від 1 до " + MAX_QUANTITY + "!");
        }
        LibraryItem item = findItem(existingBook);
        if (item == null) {
            throw new BookNotFoundException(existingBook);
        }
        item.setQuantity(quantity);
        return true;
    }

    /**
     * Видаляє книгу з фонду: знаходить позицію з книгою, що дорівнює {@code existingBook}
     * (порівняння через {@code equals}), і видаляє її разом з усіма примірниками.
     * Порядок решти позицій не змінюється.
     *
     * @param existingBook книга, яку треба видалити (не null)
     * @return {@code true} - книгу знайдено й видалено
     * @throws IllegalArgumentException якщо книга дорівнює null
     * @throws BookNotFoundException якщо такої книги у фонді немає (зокрема, фонд порожній)
     */
    public boolean delete(Book existingBook) {
        if (existingBook == null) {
            throw new IllegalArgumentException("Книга для видалення не може бути null!");
        }
        LibraryItem item = findItem(existingBook);
        if (item == null) {
            throw new BookNotFoundException(existingBook);
        }
        items.remove(item);
        return true;
    }

    /**
     * Шукає позицію фонду з такою самою книгою.
     *
     * @param bk книга
     * @return позиція фонду або {@code null}, якщо такої книги немає
     */
    private LibraryItem findItem(Book bk) {
        for (LibraryItem item : items) {
            if (item.getBook().equals(bk)) {
                return item;
            }
        }
        return null;
    }

    /**
     * Шукає позицію фонду за UUID книги (через спільний контракт {@link Identifiable}).
     * Фонд не змінюється.
     *
     * @param uuid шуканий ідентифікатор (не null)
     * @return знайдена позиція або {@code null}, якщо книги з таким UUID немає
     * @throws IllegalArgumentException якщо uuid дорівнює null
     */
    public LibraryItem findByUuid(UUID uuid) {
        return Identifiable.findByUuid(items, uuid);
    }

    /**
     * Повертає позицію фонду за UUID книги. На відміну від {@link #findByUuid(UUID)},
     * відсутність книги - помилка операції, про яку повідомляє власний виняток.
     *
     * @param uuid шуканий ідентифікатор (не null)
     * @return знайдена позиція фонду
     * @throws IllegalArgumentException якщо uuid дорівнює null
     * @throws BookNotFoundException якщо книги з таким UUID у фонді немає
     */
    public LibraryItem getByUuid(UUID uuid) {
        LibraryItem item = findByUuid(uuid);
        if (item == null) {
            throw new BookNotFoundException(uuid);
        }
        return item;
    }

    /**
     * Повертає кількість примірників заданої книги.
     *
     * @param bk книга
     * @return кількість примірників (0, якщо книги немає в бібліотеці)
     */
    public int getQuantity(Book bk) {
        LibraryItem item = findItem(bk);
        return item == null ? 0 : item.getQuantity();
    }

    /**
     * Повертає позиції фонду лише для читання: змінити колекцію ззовні неможливо,
     * додавання виконується тільки через {@link #addNewBook(Book, int)}.
     *
     * @return незмінне подання списку позицій
     */
    public List<LibraryItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Повертає кількість різних книг (позицій фонду).
     *
     * @return кількість позицій
     */
    public int size() {
        return items.size();
    }

    /**
     * Перевіряє, чи порожній фонд.
     *
     * @return {@code true}, якщо в бібліотеці немає жодної книги
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Повертає загальну кількість примірників усіх книг.
     *
     * @return сума кількостей усіх позицій
     */
    public int getTotalCopies() {
        int total = 0;
        for (LibraryItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    /**
     * Повертає всі книги бібліотеки, відсортовані в природному порядку класу {@link Book}
     * (інтерфейс {@link Comparable}: за назвою, див. {@link Book#compareTo(Book)}).
     * Сортується новий список, тому порядок позицій у самій бібліотеці не змінюється.
     * Сортування {@link Collections#sort(List)} стабільне: книги з однаковим ключем
     * залишаються в тому порядку, у якому їх додано до бібліотеки.
     *
     * @return новий відсортований список книг (порожній, якщо бібліотека порожня)
     */
    public List<Book> getSortedBooks() {
        List<Book> books = new ArrayList<>();
        for (LibraryItem item : items) {
            books.add(item.getBook());
        }
        Collections.sort(books);
        return books;
    }

    /**
     * Повертає всі книги бібліотеки, відсортовані за заданим критерієм (інтерфейс {@link Comparator},
     * наприклад один з лямбда-виразів {@link BookComparators}). Сортується новий список методом
     * {@link Collections#sort(List, Comparator)}, тому фонд бібліотеки не змінюється. Сортування стабільне.
     *
     * @param comparator критерій сортування
     * @return новий відсортований список книг (порожній, якщо бібліотека порожня)
     * @throws IllegalArgumentException якщо {@code comparator} дорівнює null
     */
    public List<Book> getSortedBooks(Comparator<Book> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Критерій сортування (Comparator) не може бути null");
        }
        List<Book> books = new ArrayList<>();
        for (LibraryItem item : items) {
            books.add(item.getBook());
        }
        Collections.sort(books, comparator);
        return books;
    }

    /**
     * Підраховує кількість примірників за видами книг (поліморфний виклик {@code getType()}).
     * Значення зберігаються в обгортках {@link Integer} (автоупакування).
     *
     * @return мапа «вид книги - кількість примірників» у порядку першої появи виду
     */
    public Map<String, Integer> countCopiesByType() {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (LibraryItem item : items) {
            String type = item.getBook().getType();
            Integer current = result.get(type);
            result.put(type, current == null ? item.getQuantity() : current + item.getQuantity());
        }
        return result;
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
     * Фонд не змінюється: знайдені позиції додаються до нового списку.
     *
     * @param fragment фрагмент назви
     * @return список знайдених позицій (порожній, якщо збігів немає)
     */
    public List<LibraryItem> searchByTitle(String fragment) {
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items) {
            if (containsIgnoreCase(item.getBook().getTitle(), fragment)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає книги, ім'я автора яких містить заданий фрагмент (без урахування регістру).
     *
     * @param fragment фрагмент імені автора
     * @return список знайдених позицій (порожній, якщо збігів немає)
     */
    public List<LibraryItem> searchByAuthor(String fragment) {
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items) {
            if (containsIgnoreCase(item.getBook().getAuthor(), fragment)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає книги, видані в заданому діапазоні років (межі включно).
     *
     * @param fromYear початковий рік
     * @param toYear кінцевий рік
     * @return список знайдених позицій (порожній, якщо збігів немає)
     */
    public List<LibraryItem> searchByYearRange(int fromYear, int toYear) {
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items) {
            int year = item.getBook().getYear();
            if (year >= fromYear && year <= toYear) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає книги, ціна яких потрапляє в заданий діапазон (межі включно).
     *
     * @param minPrice мінімальна ціна
     * @param maxPrice максимальна ціна
     * @return список знайдених позицій (порожній, якщо збігів немає)
     */
    public List<LibraryItem> searchByPriceRange(double minPrice, double maxPrice) {
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items) {
            double price = item.getBook().getPrice();
            if (price >= minPrice && price <= maxPrice) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає книги заданого жанру.
     *
     * @param genre жанр
     * @return список знайдених позицій (порожній, якщо збігів немає)
     */
    public List<LibraryItem> searchByGenre(Genre genre) {
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.getBook().getGenre() == genre) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає книги заданого класу ієрархії з урахуванням успадкування:
     * пошук за {@link PaperBook} знаходить також {@link Textbook}, а за {@link Book} - усі книги.
     *
     * @param type клас, об'єкти якого шукаємо
     * @return список знайдених позицій (порожній, якщо збігів немає)
     */
    public List<LibraryItem> searchByType(Class<? extends Book> type) {
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items) {
            if (type.isInstance(item.getBook())) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Повертає коротку інформацію про бібліотеку.
     *
     * @return назва, адреса та обсяг фонду
     */
    @Override
    public String toString() {
        return String.format("Library{name='%s', address='%s', books=%d, copies=%d}",
                name, address, size(), getTotalCopies());
    }
}
