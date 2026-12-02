package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести JUnit 5 для класу-контейнера Library та позиції фонду LibraryItem.
 */
class LibraryTest {

    private Library library;

    @BeforeEach
    void setUp() {
        library = new Library("Наукова бібліотека СумДУ", "м. Суми, вул. Римського-Корсакова, 2");
    }

    private static Book kobzar() {
        return new PaperBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION,
                CoverType.HARDCOVER, 900);
    }

    @Test
    void newLibraryShouldBeEmpty() {
        assertTrue(library.isEmpty());
        assertEquals(0, library.size());
        assertEquals(0, library.getTotalCopies());
        assertEquals("Наукова бібліотека СумДУ", library.getName());
    }

    @Test
    void addNewBookShouldAddNewItem() {
        assertEquals(3, library.addNewBook(kobzar(), 3));
        assertEquals(1, library.size());
        assertEquals(3, library.getQuantity(kobzar()));
        assertEquals(3, library.getTotalCopies());
    }

    @Test
    void addingEqualBookShouldIncreaseQuantityInsteadOfDuplicating() {
        Book first = kobzar();
        library.addNewBook(first, 3);
        library.addNewBook(new EBook("Clean Code", "Robert Martin", 2019, 450.0, 464, Genre.TECHNOLOGY,
                FileFormat.PDF, 12.5), 1);
        assertEquals(5, library.addNewBook(kobzar(), 2));
        assertEquals(2, library.size());
        assertSame(first, library.getItems().get(0).getBook());
        assertEquals(5, library.getItems().get(0).getQuantity());
        assertEquals(6, library.getTotalCopies());
    }

    @Test
    void booksThatDifferInAnyFieldOrClassShouldBeSeparateItems() {
        library.addNewBook(kobzar(), 1);
        library.addNewBook(new PaperBook("Кобзар", "Тарас Шевченко", 2020, 400.0, 720, Genre.FICTION,
                CoverType.HARDCOVER, 900), 1);
        library.addNewBook(new EBook("Кобзар", "Тарас Шевченко", 2020, 350.0, 720, Genre.FICTION,
                FileFormat.PDF, 5.0), 1);
        assertEquals(3, library.size());
    }

    @Test
    void shouldRejectInvalidArguments() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                library.addNewBook(null, 1);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                library.addNewBook(kobzar(), 0);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                library.addNewBook(kobzar(), -5);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new Library(" ", "адреса");
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                new Library("Назва", null);
            }
        });
        assertTrue(library.isEmpty());
    }

    @Test
    void shouldNotExceedMaxQuantity() {
        library.addNewBook(kobzar(), Library.MAX_QUANTITY - 1);
        assertEquals(Library.MAX_QUANTITY, library.addNewBook(kobzar(), 1));
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                library.addNewBook(kobzar(), 1);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                library.addNewBook(kobzar(), Integer.MAX_VALUE);
            }
        });
        assertEquals(Library.MAX_QUANTITY, library.getQuantity(kobzar()));
    }

    @Test
    void getItemsShouldBeReadOnly() {
        library.addNewBook(kobzar(), 1);
        List<LibraryItem> items = library.getItems();
        assertThrows(UnsupportedOperationException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                items.clear();
            }
        });
        assertThrows(UnsupportedOperationException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                items.add(items.get(0));
            }
        });
        assertEquals(1, library.size());
    }

    @Test
    void shouldCountCopiesByType() {
        for (Book book : BookFactoryTest.allTypes()) {
            library.addNewBook(book, 2);
        }
        library.addNewBook(kobzar(), 3);
        Map<String, Integer> counts = library.countCopiesByType();
        assertEquals(Integer.valueOf(7), counts.get("Паперова книга"));
        assertEquals(Integer.valueOf(2), counts.get("Підручник"));
        assertEquals(4, counts.size());
    }

    @Test
    void itemToStringShouldContainQuantity() {
        library.addNewBook(kobzar(), 4);
        String text = library.getItems().get(0).toString();
        assertTrue(text.startsWith("PaperBook{title='Кобзар'"));
        assertTrue(text.endsWith("примірників: 4"));
        assertTrue(library.toString().contains("books=1, copies=4"));
    }
}
