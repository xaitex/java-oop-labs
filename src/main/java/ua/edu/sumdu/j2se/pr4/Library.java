package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Бібліотека - клас-контейнер, що володіє колекцією книг (агрегація).
 * Фонд зберігається у списку {@code ArrayList<LibraryItem>}: кожна позиція містить книгу
 * та кількість її примірників. Однакові книги (за {@link Book#equals(Object)}) не дублюються -
 * під час повторного додавання збільшується кількість примірників наявної позиції.
 */
public class Library {

    /** Максимальна кількість примірників однієї книги. */
    public static final int MAX_QUANTITY = 100000;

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
     *
     * @param bk книга (не null)
     * @param quantity кількість примірників, що додаються (більше 0)
     * @return кількість примірників цієї книги після додавання
     * @throws IllegalArgumentException якщо книга null, кількість не додатна
     *                                  або загальна кількість перевищить {@link #MAX_QUANTITY}
     */
    public int addNewBook(Book bk, int quantity) {
        if (bk == null) {
            throw new IllegalArgumentException("Книга не може бути null!");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Кількість примірників має бути більшою за 0!");
        }
        LibraryItem existing = findItem(bk);
        int current = existing == null ? 0 : existing.getQuantity();
        if (quantity > MAX_QUANTITY - current) {
            throw new IllegalArgumentException("Кількість примірників однієї книги не може перевищувати "
                    + MAX_QUANTITY + "!");
        }
        if (existing == null) {
            items.add(new LibraryItem(bk, quantity));
            return quantity;
        }
        existing.addQuantity(quantity);
        return existing.getQuantity();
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
