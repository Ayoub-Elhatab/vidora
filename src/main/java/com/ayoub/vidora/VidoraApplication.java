package com.ayoub.vidora;


import com.ayoub.vidora.controllers.MainController;
import com.ayoub.vidora.utils.ViewLoader;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.io.InputStream;
import java.util.Objects;

/**
 * Entry point of the Vidora desktop application.
 * <p>
 * Creates the application context, loads the main view and shows the primary stage.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class VidoraApplication extends Application {

    private static final String MAIN_VIEW = "/fxml/MainView.fxml";
    private static final String STYLESHEET = "/css/styles.css";
    private static final String APP_ICON = "/images/app-icon.png";
    private static final String BRAND_FONT = "/fonts/Caveat-Bold.ttf";

    private AppContext context;

    /**
     * Builds and displays the main window.
     *
     * @param primaryStage the primary stage provided by the JavaFX runtime
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        loadFonts();
        context = new AppContext();

        ViewLoader.Loaded<MainController> main = ViewLoader.load(MAIN_VIEW);
        main.controller().init(context);

        Parent root = main.root();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource(STYLESHEET)).toExternalForm());

        primaryStage.setTitle("Vidora");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(790);
        loadIcon(primaryStage);
        primaryStage.show();
    }

    /**
     * Registers the bundled brand font so the stylesheet can reference it by
     * family name. JavaFX CSS cannot load font files on its own.
     */
    private void loadFonts() {
        try (InputStream fontStream = getClass().getResourceAsStream(BRAND_FONT)) {
            if (fontStream != null) {
                Font.loadFont(fontStream, 30);
            }
        } catch (Exception ignored) {
            // The brand label falls back to the default font.
        }
    }

    /**
     * Sets the window icon, leaving the default one in place when the image
     * cannot be read.
     *
     * @param stage the stage to decorate
     */
    private void loadIcon(Stage stage) {
        try (InputStream iconStream = getClass().getResourceAsStream(APP_ICON)) {
            if (iconStream != null) {
                stage.getIcons().add(new Image(iconStream));
            }
        } catch (Exception ignored) {
            // The application remains usable without a window icon.
        }
    }

    /**
     * Releases background resources when the window is closed.
     */
    @Override
    public void stop() {
        if (context != null) {
            context.shutdown();
        }
    }

    /**
     * Launches the JavaFX runtime.
     *
     * @param args command line arguments, forwarded to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }
}
