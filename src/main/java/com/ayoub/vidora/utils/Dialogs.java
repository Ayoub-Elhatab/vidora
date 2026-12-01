package com.ayoub.vidora.utils;


import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

/**
 * Small helpers around the standard JavaFX dialogs so every message in the
 * application looks the same.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public final class Dialogs {

    /**
     * Utility class, not meant to be instantiated.
     */
    private Dialogs() {
    }

    /**
     * Shows an error dialog.
     *
     * @param header short headline
     * @param message the detailed message
     */
    public static void error(String header, String message) {
        show(Alert.AlertType.ERROR, "Vidora", header, message);
    }

    /**
     * Shows an informational dialog.
     *
     * @param header short headline
     * @param message the detailed message
     */
    public static void info(String header, String message) {
        show(Alert.AlertType.INFORMATION, "Vidora", header, message);
    }

    /**
     * Asks the user to confirm an action.
     *
     * @param header short headline
     * @param message the detailed message
     * @return true when the user confirmed
     */
    public static boolean confirm(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Vidora");
        alert.setHeaderText(header);
        alert.setContentText(message);
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.OK;
    }

    /**
     * Builds and shows a modal dialog.
     *
     * @param type the dialog type
     * @param title the window title
     * @param header  the headline
     * @param message the detailed message
     */
    private static void show(Alert.AlertType type, String title, String header, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
