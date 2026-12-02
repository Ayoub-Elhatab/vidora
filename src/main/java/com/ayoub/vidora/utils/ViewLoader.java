package com.ayoub.vidora.utils;


import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;
import java.net.URL;

/**
 * Loads FXML views and returns both the root node and its controller.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public final class ViewLoader {

    /**
     * Utility class, not meant to be instantiated.
     */
    private ViewLoader() {
    }

    /**
     * Loads an FXML view from the classpath.
     *
     * @param location classpath location, for example
     *                 {@code /com/ayoub/vidora/fxml/MainView.fxml}
     * @param <C> the controller type declared by the view
     * @return the loaded root node and its controller
     * @throws IllegalStateException when the view is missing or malformed
     */
    public static <C> Loaded<C> load(String location) {
        URL resource = ViewLoader.class.getResource(location);
        if (resource == null) {
            throw new IllegalStateException("View not found on the classpath: " + location);
        }
        try {
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            return new Loaded<>(root, loader.getController());
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to load the view " + location, ex);
        }
    }

    /**
     * A loaded view.
     *
     * @param root the root node
     * @param controller the controller instance created by the loader
     * @param <C> the controller type
     */
    public record Loaded<C>(Parent root, C controller) {
    }
}
