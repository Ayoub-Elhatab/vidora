package com.ayoub.vidora.utils;


import com.ayoub.vidora.controllers.AlertController;
import com.ayoub.vidora.enums.AlertType;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import java.util.Objects;

/**
 * Shows the Vidora dialogs so every message in the application looks the same.
 * The dialogs are undecorated modal windows built from {@code AlertView.fxml},
 * not the default JavaFX alerts.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public final class Dialogs {

    private static final String ALERT_VIEW = "/fxml/AlertView.fxml";
    private static final String STYLESHEET = "/css/styles.css";

    /**
     * Utility class, not meant to be instantiated.
     */
    private Dialogs() {
    }

    /**
     * Shows an error dialog.
     *
     * @param header  short headline
     * @param message the detailed message
     */
    public static void error(String header, String message) {
        show(AlertType.ERROR, header, message, false);
    }

    /**
     * Shows an informational dialog.
     *
     * @param header  short headline
     * @param message the detailed message
     */
    public static void info(String header, String message) {
        show(AlertType.INFO, header, message, false);
    }

    /**
     * Asks the user to confirm an action.
     *
     * @param header short headline
     * @param message the detailed message
     * @return true when the user confirmed
     */
    public static boolean confirm(String header, String message) {
        return show(AlertType.CONFIRM, header, message, true);
    }

    /**
     * Builds, shows and waits for one dialog.
     *
     * @param type the kind of message
     * @param title the headline
     * @param message the detailed message
     * @param cancellable true to offer a Cancel button
     * @return true when the user pressed OK
     */
    private static boolean show(AlertType type, String title, String message, boolean cancellable) {
        ViewLoader.Loaded<AlertController> loaded = ViewLoader.load(ALERT_VIEW);
        Window owner = activeWindow();

        Stage stage = new Stage();
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.initModality(Modality.APPLICATION_MODAL);
        if (owner != null) {
            stage.initOwner(owner);
        }
        loaded.controller().init(stage, type, title, message, cancellable);

        Scene scene = new Scene(loaded.root());
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(Objects.requireNonNull(
                Dialogs.class.getResource(STYLESHEET)).toExternalForm());
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                stage.close();
            }
        });

        stage.setScene(scene);
        stage.setOnShown(event -> centerOnOwner(stage, owner));
        stage.showAndWait();

        return loaded.controller().isConfirmed();
    }

    /**
     * Finds the window the dialog should belong to.
     *
     * @return the focused window, any visible window otherwise, null when the
     *         application has none
     */
    private static Window activeWindow() {
        return Window.getWindows().stream()
                .filter(Window::isShowing)
                .filter(Window::isFocused)
                .findFirst()
                .orElseGet(() -> Window.getWindows().stream()
                        .filter(Window::isShowing)
                        .findFirst()
                        .orElse(null));
    }

    /**
     * Places the dialog in the middle of the window that owns it.
     *
     * @param stage the dialog window, already sized
     * @param owner the window to center on, may be null
     */
    private static void centerOnOwner(Stage stage, Window owner) {
        if (owner == null) {
            return;
        }
        stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2);
        stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2);
    }
}