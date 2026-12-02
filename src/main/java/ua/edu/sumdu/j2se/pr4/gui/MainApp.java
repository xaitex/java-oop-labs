package ua.edu.sumdu.j2se.pr4.gui;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ua.edu.sumdu.j2se.pr4.CoverType;
import ua.edu.sumdu.j2se.pr4.FileFormat;
import ua.edu.sumdu.j2se.pr4.Genre;
import ua.edu.sumdu.j2se.pr4.Library;
import ua.edu.sumdu.j2se.pr4.LibraryItem;
import ua.edu.sumdu.j2se.pr4.LoadResult;
import ua.edu.sumdu.j2se.pr4.TextFileStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Клас-стартер графічного інтерфейсу JavaFX для бібліотеки книг.
 * <p>
 * Вікно має три блоки: форму додавання книги (вид книги та її атрибути, кнопка «Додати»),
 * короткий список усієї колекції (вид, назва, автор і UUID) та пошук за UUID (поле, кнопка «Знайти»
 * і блок з повною інформацією про знайдену книгу). Під час запуску бібліотека зчитується з файлу
 * input.txt у поточній папці (якщо файл є), тому UUID у вікні збігаються з UUID консольної програми.
 * Уся логіка виконується в {@link LibraryGuiModel}.
 */
public class MainApp extends Application {

    /** Файл даних, з якого зчитується бібліотека і в який її можна зберегти. */
    private static final Path DATA_FILE = Paths.get("input.txt");

    private static final String ERROR_STYLE = "-fx-text-fill: #b00020;";
    private static final String OK_STYLE = "-fx-text-fill: #1b5e20;";
    private static final String INFO_STYLE = "-fx-text-fill: #8a5a00;";

    private LibraryGuiModel model;

    private final ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList(LibraryGuiModel.TYPES));
    private final GridPane formGrid = new GridPane();
    private final Map<String, Control> inputs = new HashMap<>();
    private final TextField quantityField = new TextField("1");
    private final Label addStatus = new Label();

    private final ListView<LibraryItem> listView = new ListView<>();
    private final Label countLabel = new Label();

    private final TextField uuidField = new TextField();
    private final Label searchStatus = new Label();
    private final TextArea detailsArea = new TextArea();

    /**
     * Створює й показує головне вікно.
     *
     * @param stage головна сцена JavaFX
     */
    @Override
    public void start(Stage stage) {
        String loadMessage = loadLibrary();

        Label header = new Label("Бібліотека «" + model.getLibrary().getName() + "»");
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label subHeader = new Label("Практична робота №16: UUID + JavaFX GUI (Варіант 2). " + loadMessage);
        VBox top = new VBox(4, header, subHeader);
        top.setPadding(new Insets(10, 12, 6, 12));

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setLeft(createAddForm());
        root.setCenter(createListAndSearch());

        refreshList();
        stage.setTitle("Бібліотека книг - UUID + JavaFX GUI");
        stage.setScene(new Scene(root, 1180, 720));
        stage.show();
    }

    /**
     * Зчитує бібліотеку з input.txt або створює порожню, якщо файлу немає чи його неможливо прочитати.
     *
     * @return повідомлення про результат зчитування
     */
    private String loadLibrary() {
        if (!Files.exists(DATA_FILE)) {
            model = new LibraryGuiModel(Library.createDefault());
            return "Файл input.txt не знайдено - бібліотека порожня.";
        }
        try {
            LoadResult result = new TextFileStorage(DATA_FILE).load();
            model = new LibraryGuiModel(result.library());
            String message = "Зчитано з input.txt: " + result.library().size() + " книг(и).";
            return result.hasErrors() ? message + " Пропущено некоректних записів: " + result.errors().size()
                    : message;
        } catch (IOException | IllegalArgumentException e) {
            model = new LibraryGuiModel(Library.createDefault());
            return "Не вдалося прочитати input.txt (" + e.getMessage() + ") - бібліотека порожня.";
        }
    }

    /**
     * Створює форму додавання книги.
     *
     * @return блок форми
     */
    private VBox createAddForm() {
        Label title = new Label("Додати книгу");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        formGrid.setHgap(8);
        formGrid.setVgap(6);
        ColumnConstraints labels = new ColumnConstraints(120);
        ColumnConstraints fields = new ColumnConstraints(190);
        formGrid.getColumnConstraints().addAll(labels, fields);

        typeBox.setMaxWidth(Double.MAX_VALUE);
        typeBox.setOnAction(event -> rebuildForm());
        typeBox.getSelectionModel().select("PaperBook");
        rebuildForm();

        Button addButton = new Button("Додати");
        addButton.setDefaultButton(false);
        addButton.setPrefWidth(120);
        addButton.setOnAction(event -> addBook());

        addStatus.setWrapText(true);
        addStatus.setMaxWidth(320);

        VBox box = new VBox(10, title, formGrid, addButton, addStatus);
        box.setPadding(new Insets(6, 12, 12, 12));
        box.setPrefWidth(345);
        return box;
    }

    /**
     * Перебудовує поля форми відповідно до обраного виду книги. Значення спільних полів
     * (назва, автор тощо) зберігаються, бо елементи введення повторно використовуються.
     */
    private void rebuildForm() {
        String type = typeBox.getValue();
        formGrid.getChildren().clear();
        int row = 0;
        formGrid.addRow(row++, new Label(LibraryGuiModel.label("type") + ":"), typeBox);
        for (String field : LibraryGuiModel.formFields(type)) {
            Control control = inputs.get(field);
            if (control == null) {
                control = createInput(field);
                inputs.put(field, control);
            }
            formGrid.addRow(row++, new Label(LibraryGuiModel.label(field) + ":"), control);
        }
        formGrid.addRow(row, new Label("Примірників:"), quantityField);
    }

    /**
     * Створює елемент введення для поля: список для перерахувань, текстове поле для інших значень.
     *
     * @param field назва поля
     * @return елемент введення
     */
    private static Control createInput(String field) {
        switch (field) {
            case "genre":
                return enumBox(Genre.values());
            case "fileFormat":
                return enumBox(FileFormat.values());
            case "coverType":
                return enumBox(CoverType.values());
            default:
                TextField text = new TextField();
                text.setPromptText(hint(field));
                return text;
        }
    }

    /**
     * Створює список вибору з константами перерахування (перша константа обрана за замовчуванням).
     *
     * @param values константи
     * @param <E>    тип перерахування
     * @return список вибору
     */
    private static <E extends Enum<E>> ComboBox<E> enumBox(E[] values) {
        ComboBox<E> box = new ComboBox<>(FXCollections.observableArrayList(values));
        box.getSelectionModel().selectFirst();
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    /**
     * Повертає підказку для текстового поля.
     *
     * @param field назва поля
     * @return текст підказки
     */
    private static String hint(String field) {
        switch (field) {
            case "year":
                return "1450-2026";
            case "price":
                return "наприклад, 250.50";
            case "pages":
            case "weightGrams":
            case "durationMinutes":
                return "ціле число > 0";
            case "fileSizeMb":
                return "наприклад, 3.5";
            case "gradeLevel":
                return "1-12";
            default:
                return "";
        }
    }

    /**
     * Читає значення з елементів форми, додає книгу через модель і оновлює список.
     */
    private void addBook() {
        String type = typeBox.getValue();
        Map<String, String> values = new LinkedHashMap<>();
        for (String field : LibraryGuiModel.formFields(type)) {
            Control control = inputs.get(field);
            if (control instanceof TextField) {
                values.put(field, ((TextField) control).getText());
            } else {
                Object value = ((ComboBox<?>) control).getValue();
                values.put(field, value == null ? null : ((Enum<?>) value).name());
            }
        }
        try {
            int before = model.getLibrary().size();
            LibraryItem item = model.addBook(type, values, quantityField.getText());
            refreshList();
            listView.getSelectionModel().select(item);
            listView.scrollTo(item);
            if (model.getLibrary().size() > before) {
                showStatus(addStatus, "Додано: " + item.getBook().toShortString(), OK_STYLE);
            } else {
                showStatus(addStatus, "Така книга вже є - кількість примірників тепер " + item.getQuantity()
                        + " (UUID: " + item.getUuid() + ")", INFO_STYLE);
            }
        } catch (IllegalArgumentException e) {
            showStatus(addStatus, "Помилка: " + e.getMessage(), ERROR_STYLE);
        }
    }

    /**
     * Створює блок зі скороченим списком колекції та блок пошуку за UUID.
     *
     * @return блок списку та пошуку
     */
    private VBox createListAndSearch() {
        Label listTitle = new Label("Усі книги (коротко: вид, назва, автор, UUID)");
        listTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        listView.setCellFactory(view -> new ListCell<LibraryItem>() {
            @Override
            protected void updateItem(LibraryItem item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : LibraryGuiModel.shortLine(item));
            }
        });
        listView.setPrefHeight(260);
        listView.getSelectionModel().selectedItemProperty().addListener((observable, oldItem, item) -> {
            if (item != null) {
                uuidField.setText(item.getUuid().toString());
            }
        });
        Button saveButton = new Button("Зберегти у input.txt");
        saveButton.setOnAction(event -> saveLibrary());
        Label hint = new Label("Клацніть книгу в списку, щоб підставити її UUID у поле пошуку.");
        HBox listButtons = new HBox(12, countLabel, saveButton, hint);

        Label searchTitle = new Label("Пошук за UUID");
        searchTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        uuidField.setPromptText("xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx");
        uuidField.setOnAction(event -> search());
        HBox.setHgrow(uuidField, Priority.ALWAYS);
        Button findButton = new Button("Знайти");
        findButton.setPrefWidth(100);
        findButton.setOnAction(event -> search());
        HBox searchRow = new HBox(8, uuidField, findButton);

        detailsArea.setEditable(false);
        detailsArea.setWrapText(true);
        detailsArea.setPrefRowCount(12);
        detailsArea.setStyle("-fx-font-family: 'Consolas', monospace;");
        searchStatus.setWrapText(true);

        VBox box = new VBox(8, listTitle, listView, listButtons, searchTitle, searchRow, searchStatus, detailsArea);
        VBox.setVgrow(listView, Priority.ALWAYS);
        box.setPadding(new Insets(6, 12, 12, 6));
        return box;
    }

    /**
     * Шукає книгу за UUID з поля введення та показує повну інформацію або повідомлення.
     */
    private void search() {
        detailsArea.clear();
        try {
            LibraryItem item = model.findByUuid(uuidField.getText());
            if (item == null) {
                showStatus(searchStatus, "Книгу з UUID " + uuidField.getText().trim() + " не знайдено.", INFO_STYLE);
            } else {
                detailsArea.setText(LibraryGuiModel.details(item));
                showStatus(searchStatus, "Знайдено: " + item.getBook().toShortString(), OK_STYLE);
            }
        } catch (IllegalArgumentException e) {
            showStatus(searchStatus, "Помилка: " + e.getMessage(), ERROR_STYLE);
        }
    }

    /**
     * Зберігає бібліотеку у файл input.txt.
     */
    private void saveLibrary() {
        try {
            new TextFileStorage(DATA_FILE).save(model.getLibrary());
            showStatus(addStatus, "Бібліотеку збережено у файл " + DATA_FILE.toAbsolutePath(), OK_STYLE);
        } catch (IOException e) {
            showStatus(addStatus, "Помилка збереження: " + e.getMessage(), ERROR_STYLE);
        }
    }

    /**
     * Оновлює скорочений список книг і лічильник.
     */
    private void refreshList() {
        listView.getItems().setAll(model.getLibrary().getItems());
        countLabel.setText("Книг: " + model.getLibrary().size() + ", примірників: "
                + model.getLibrary().getTotalCopies());
    }

    /**
     * Показує повідомлення заданим кольором.
     *
     * @param label мітка для повідомлення
     * @param text  текст
     * @param style стиль (колір)
     */
    private static void showStatus(Label label, String text, String style) {
        label.setText(text);
        label.setStyle(style);
    }

    /**
     * Точка входу для запуску з Maven ({@code mvn javafx:run}) або з IDE.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        launch(args);
    }
}
