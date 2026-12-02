package ua.edu.sumdu.j2se.pr4;

import java.text.Collator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Абстрактний базовий клас сутності "Книга" (Варіант 2) з валідацією вхідних даних.
 * Об'єкт класу Book створити неможливо: у програмі існують лише конкретні види книг
 * ({@link EBook}, {@link PaperBook}, {@link AudioBook}, {@link Textbook}), а цей клас містить
 * їхні спільні атрибути, валідацію та поведінку.
 * <p>
 * Клас реалізує інтерфейс {@link Comparable}: природний порядок книг - за назвою
 * (див. {@link #compareTo(Book)}), тому список книг можна відсортувати методом
 * {@code Collections.sort(...)} або {@code List.sort(null)}.
 * <p>
 * Клас реалізує інтерфейс {@link Identifiable}: кожна книга під час створення автоматично
 * отримує унікальний ідентифікатор {@link UUID} ({@code UUID.randomUUID()}), який не змінюється
 * і зберігається у файлах даних, тому залишається тим самим між запусками програми.
 */
public abstract class Book implements Comparable<Book>, Identifiable {

    /**
     * Правила порівняння рядків за українським алфавітом (і, ї, є, ґ стоять на своїх місцях,
     * великі й малі літери спочатку вважаються однаковими).
     */
    private static final Collator TITLE_ORDER = Collator.getInstance(Locale.forLanguageTag("uk-UA"));

    private String title;
    private String author;
    private int year;
    private double price;
    private int pages;
    private Genre genre;
    private UUID uuid = UUID.randomUUID();

    /**
     * Основний конструктор для створення об'єкта книги.
     * Виконує валідацію всіх вхідних параметрів через сетери.
     *
     * @param title назва книги (не може бути порожньою)
     * @param author автор книги (не може бути порожнім)
     * @param year рік видання (від 1450 до 2026)
     * @param price ціна книги (не може бути від'ємною)
     * @param pages кількість сторінок (більше 0)
     * @param genre жанр книги (не null)
     * @throws IllegalArgumentException якщо будь-який параметр некоректний
     */
    protected Book(String title, String author, int year, double price, int pages, Genre genre) {
        setTitle(title);
        setAuthor(author);
        setYear(year);
        setPrice(price);
        setPages(pages);
        setGenre(genre);
    }

    /**
     * Конструктор з 5 параметрами (жанр за замовчуванням: {@link Genre#OTHER}).
     *
     * @param title назва книги
     * @param author автор книги
     * @param year рік видання
     * @param price ціна книги
     * @param pages кількість сторінок
     * @throws IllegalArgumentException якщо будь-який параметр некоректний
     */
    protected Book(String title, String author, int year, double price, int pages) {
        this(title, author, year, price, pages, Genre.OTHER);
    }

    /**
     * Перевантажений конструктор із 4 параметрами (встановлює 100 сторінок за замовчуванням).
     *
     * @param title назва книги
     * @param author автор книги
     * @param year рік видання
     * @param price ціна книги
     * @throws IllegalArgumentException якщо будь-який параметр некоректний
     */
    protected Book(String title, String author, int year, double price) {
        this(title, author, year, price, 100);
    }

    /**
     * Повертає назву книги.
     *
     * @return назва книги
     */
    public String getTitle() { return title; }

    /**
     * Встановлює назву книги.
     *
     * @param title нова назва (не null і не порожня)
     * @throws InvalidFieldValueException якщо назва порожня або null
     */
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidFieldValueException("title", title, "Назва книги не може бути порожньою!");
        }
        this.title = title.trim();
    }

    /**
     * Повертає автора книги.
     *
     * @return автор книги
     */
    public String getAuthor() { return author; }

    /**
     * Встановлює автора книги.
     *
     * @param author новий автор (не null і не порожній)
     * @throws InvalidFieldValueException якщо автор порожній або null
     */
    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new InvalidFieldValueException("author", author, "Автор книги не може бути порожнім!");
        }
        this.author = author.trim();
    }

    /**
     * Повертає рік видання.
     *
     * @return рік видання
     */
    public int getYear() { return year; }

    /**
     * Встановлює рік видання.
     *
     * @param year рік видання (від 1450 до 2026)
     * @throws InvalidFieldValueException якщо рік поза допустимим діапазоном
     */
    public void setYear(int year) {
        if (year < 1450 || year > 2026) {
            throw new InvalidFieldValueException("year", year, "Рік видання повинен бути в межах від 1450 до 2026!");
        }
        this.year = year;
    }

    /**
     * Повертає ціну книги.
     *
     * @return ціна книги в гривнях
     */
    public double getPrice() { return price; }

    /**
     * Встановлює ціну книги.
     *
     * @param price ціна (не від'ємна, скінченна)
     * @throws InvalidFieldValueException якщо ціна від'ємна, NaN або нескінченна
     */
    public void setPrice(double price) {
        if (price < 0 || Double.isNaN(price) || Double.isInfinite(price)) {
            throw new InvalidFieldValueException("price", price, "Ціна книги не може бути від'ємною!");
        }
        this.price = price;
    }

    /**
     * Повертає кількість сторінок.
     *
     * @return кількість сторінок
     */
    public int getPages() { return pages; }

    /**
     * Встановлює кількість сторінок.
     *
     * @param pages кількість сторінок (більше 0)
     * @throws InvalidFieldValueException якщо значення не додатне
     */
    public void setPages(int pages) {
        if (pages <= 0) {
            throw new InvalidFieldValueException("pages", pages, "Кількість сторінок має бути більшою за нуль!");
        }
        this.pages = pages;
    }

    /**
     * Повертає жанр книги.
     *
     * @return жанр книги
     */
    public Genre getGenre() { return genre; }

    /**
     * Встановлює жанр книги.
     *
     * @param genre новий жанр (не null)
     * @throws InvalidFieldValueException якщо жанр дорівнює null
     */
    public void setGenre(Genre genre) {
        if (genre == null) {
            throw new InvalidFieldValueException("genre", genre, "Жанр книги не може бути null!");
        }
        this.genre = genre;
    }

    /**
     * Повертає всі атрибути об'єкта у вигляді впорядкованої пари «назва поля — значення»
     * для збереження у файл. Першим іде поле {@code type} з назвою фактичного класу,
     * за яким під час зчитування визначається, об'єкт якого класу треба створити, другим - {@code uuid}.
     * Похідні класи перевизначають метод і додають власні поля (поліморфізм).
     * Числа зберігаються як {@link Integer}/{@link Double}, перерахування — назвою константи.
     *
     * @return упорядкована мапа полів об'єкта
     */
    public Map<String, Object> toFieldMap() {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("type", getClass().getSimpleName());
        fields.put("uuid", uuid.toString());
        fields.put("title", title);
        fields.put("author", author);
        fields.put("year", year);
        fields.put("price", price);
        fields.put("pages", pages);
        fields.put("genre", genre.name());
        return fields;
    }

    /**
     * Повертає назву виду книги для відображення користувачу.
     * Абстрактний метод: кожен конкретний клас ієрархії реалізує його по-своєму (поліморфізм).
     *
     * @return назва виду книги
     */
    public abstract String getType();

    /**
     * Повертає унікальний ідентифікатор книги (реалізація контракту {@link Identifiable}).
     *
     * @return UUID книги
     */
    @Override
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Відновлює UUID, збережений у файлі даних, щоб ідентифікатор книги не змінювався між запусками.
     * Метод доступний лише в межах пакета (його викликає {@link BookFactory} під час зчитування файлу).
     *
     * @param uuid збережений UUID (не null)
     * @throws IllegalArgumentException якщо uuid дорівнює null
     */
    void restoreUuid(UUID uuid) {
        if (uuid == null) {
            throw new IllegalArgumentException("UUID книги не може бути null!");
        }
        this.uuid = uuid;
    }

    /**
     * Повертає коротке подання книги для списків: вид (клас), назва, автор і UUID,
     * без решти атрибутів. Наприклад: {@code PaperBook: Кобзар (Тарас Шевченко) | UUID: ...}.
     *
     * @return короткий рядок з назвою та UUID
     */
    public String toShortString() {
        return getClass().getSimpleName() + ": " + title + " (" + author + ") | UUID: " + uuid;
    }

    /**
     * Повертає текстове подання об'єкта з усіма атрибутами та UUID. Назва типу береться з фактичного
     * класу об'єкта, тому для похідних класів виводиться їхня власна назва.
     *
     * @return рядок з даними книги
     */
    @Override
    public String toString() {
        return String.format("%s{uuid=%s, title='%s', author='%s', year=%d, price=%.2f грн, pages=%d, genre=%s}",
                getClass().getSimpleName(), uuid, title, author, year, price, pages, genre);
    }

    /**
     * Порівнює книги за змістом (клас і всі атрибути). UUID у порівнянні не враховується:
     * він ідентифікує конкретний об'єкт, а дві книги з однаковими даними вважаються однією
     * позицією фонду ({@link Library#addNewBook(Book, int)} лише збільшує кількість примірників).
     *
     * @param o об'єкт для порівняння
     * @return {@code true}, якщо книги однакові за змістом
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return year == book.year &&
                pages == book.pages &&
                genre == book.genre &&
                Double.compare(book.price, price) == 0 &&
                Objects.equals(title, book.title) &&
                Objects.equals(author, book.author);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, author, year, price, pages, genre);
    }

    /**
     * Порівнює книги для сортування. Критерій сортування - назва книги (атрибут базового класу),
     * яка порівнюється за українським алфавітом без урахування регістру.
     * Щоб порядок був однозначним, книги з однаковою назвою додатково впорядковуються
     * за точним написанням назви, потім за автором, роком видання та назвою класу.
     * Якщо всі ці значення збігаються, метод повертає 0, а стабільне сортування
     * ({@code Collections.sort}) зберігає початковий порядок таких книг.
     * Примітка: результат 0 не означає рівність за {@link #equals(Object)}, бо ціна,
     * кількість сторінок і поля похідних класів у сортуванні не враховуються.
     *
     * @param other книга, з якою порівнюється поточна (не null)
     * @return від'ємне число, 0 або додатне число, якщо поточна книга має стояти
     *         відповідно раніше, на тому самому місці або пізніше за other
     * @throws NullPointerException якщо other дорівнює null (вимога контракту Comparable)
     */
    @Override
    public int compareTo(Book other) {
        Objects.requireNonNull(other, "Книга для порівняння не може бути null");
        int result = TITLE_ORDER.compare(title, other.title);
        if (result == 0) {
            result = title.compareTo(other.title);
        }
        if (result == 0) {
            result = TITLE_ORDER.compare(author, other.author);
        }
        if (result == 0) {
            result = author.compareTo(other.author);
        }
        if (result == 0) {
            result = Integer.compare(year, other.year);
        }
        if (result == 0) {
            result = getClass().getSimpleName().compareTo(other.getClass().getSimpleName());
        }
        return result;
    }
}
