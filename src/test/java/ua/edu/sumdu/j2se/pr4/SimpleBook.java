package ua.edu.sumdu.j2se.pr4;

/**
 * Найпростіша конкретна реалізація абстрактного класу {@link Book}, яка існує лише в автотестах.
 * Дає змогу перевірити спільну логіку базового класу (конструктори, валідацію, сортування)
 * без прив'язки до полів похідних класів.
 */
class SimpleBook extends Book {

    SimpleBook(String title, String author, int year, double price, int pages, Genre genre) {
        super(title, author, year, price, pages, genre);
    }

    SimpleBook(String title, String author, int year, double price, int pages) {
        super(title, author, year, price, pages);
    }

    SimpleBook(String title, String author, int year, double price) {
        super(title, author, year, price);
    }

    @Override
    public String getType() {
        return "Тестова книга";
    }
}
