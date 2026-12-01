package com.ayoub.vidora.controllers;


import com.ayoub.vidora.enums.AlertType;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import lombok.Getter;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Drives the Vidora dialog: badge colour, icon, texts and the two buttons.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class AlertController {

    @FXML private StackPane iconBadge;
    @FXML private FontIcon icon;
    @FXML private Label titleLabel;
    @FXML private Label messageLabel;
    @FXML private Button okButton;
    @FXML private Button cancelButton;

    private Stage stage;

    /** True once the user pressed OK, false after Cancel, the close cross or Escape. */
    @Getter
    private boolean confirmed;


    /**
     * Fills the dialog and chooses which buttons it shows.
     *
     * @param stage the window hosting this dialog, closed by the buttons
     * @param type the kind of message, decides the icon and the colours
     * @param title the headline
     * @param message the detailed message
     * @param cancellable true to show the Cancel button, for a confirmation
     */
    public void init(Stage stage, AlertType type, String title, String message, boolean cancellable) {
        this.stage = stage;

        iconBadge.getStyleClass().add(type.getBadgeStyleClass());
        icon.setIconLiteral(type.getIconLiteral());
        titleLabel.setText(title);
        messageLabel.setText(message);

        cancelButton.setVisible(cancellable);
        cancelButton.setManaged(cancellable);
        okButton.setDefaultButton(true);
    }

    /**
     * Accepts the dialog and closes it.
     */
    @FXML
    private void confirm() {
        confirmed = true;
        stage.close();
    }

    /**
     * Dismisses the dialog without accepting it.
     */
    @FXML
    private void cancel() {
        confirmed = false;
        stage.close();
    }
}