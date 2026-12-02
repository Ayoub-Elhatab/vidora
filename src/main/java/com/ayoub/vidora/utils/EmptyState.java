package com.ayoub.vidora.utils;


import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Builds the placeholder shown by a list view while it holds no item.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public final class EmptyState {

    /**
     * Utility class, not meant to be instantiated.
     */
    private EmptyState() {
    }

    /**
     * Builds a centered icon and message.
     *
     * @param iconLiteral the Ikonli literal of the icon, for example
     *                    {@code fas-download}
     * @param message the sentence shown under the icon
     * @return the node to pass to {@code ListView.setPlaceholder}
     */
    public static Node of(String iconLiteral, String message) {
        FontIcon icon = new FontIcon(iconLiteral);
        icon.setIconSize(52);
        icon.getStyleClass().add("empty-state-icon");

        Label label = new Label(message);
        label.getStyleClass().add("empty-state-text");

        VBox box = new VBox(14, icon, label);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("empty-state");
        return box;
    }
}