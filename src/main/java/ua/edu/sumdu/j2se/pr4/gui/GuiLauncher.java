package ua.edu.sumdu.j2se.pr4.gui;

import javafx.application.Application;

/**
 * Допоміжна точка входу для запуску GUI командою {@code java -cp ...} без модулів JavaFX.
 * Клас не успадковує {@link Application}, тому JVM не вимагає JavaFX у module-path під час старту,
 * а вже потім запускає {@link MainApp}.
 */
public final class GuiLauncher {

    private GuiLauncher() {
    }

    /**
     * Запускає вікно {@link MainApp}.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
