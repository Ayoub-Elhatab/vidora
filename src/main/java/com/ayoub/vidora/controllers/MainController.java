package com.ayoub.vidora.controllers;


import com.ayoub.vidora.AppContext;
import com.ayoub.vidora.utils.BinaryLocator;
import com.ayoub.vidora.utils.ViewLoader;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import java.util.ArrayList;
import java.util.List;

/**
 * Hosts the application shell: the sidebar navigation, the content area and the
 * warning shown when the external tools are missing.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class MainController {

    private static final String DOWNLOAD_VIEW = "/fxml/DownloadView.fxml";
    private static final String HISTORY_VIEW = "/fxml/HistoryView.fxml";
    private static final String ABOUT_VIEW = "/fxml/AboutView.fxml";
    private static final String ACTIVE_STYLE = "nav-button-active";

    @FXML private StackPane viewContainer;
    @FXML private Button downloadNavButton;
    @FXML private Button historyNavButton;
    @FXML private Button aboutNavButton;
    @FXML private HBox warningBar;
    @FXML private Label statusLabel;

    private Parent downloadView;
    private Parent historyView;
    private Parent aboutView;


    /**
     * Loads the child views and starts the check of the external tools.
     *
     * @param context the application context holding every service
     */
    public void init(AppContext context) {
        ViewLoader.Loaded<DownloadController> download = ViewLoader.load(DOWNLOAD_VIEW);
        download.controller().init(context);
        downloadView = download.root();

        ViewLoader.Loaded<HistoryController> history = ViewLoader.load(HISTORY_VIEW);
        history.controller().init(context);
        historyView = history.root();

        ViewLoader.Loaded<Object> about = ViewLoader.load(ABOUT_VIEW);
        aboutView = about.root();

        viewContainer.getChildren().setAll(downloadView);
        markActive(downloadNavButton);

        checkTools(context.getBinaryLocator());
    }

    /**
     * Shows the download view.
     */
    @FXML
    private void showDownloads() {
        viewContainer.getChildren().setAll(downloadView);
        markActive(downloadNavButton);
    }

    /**
     * Shows the history view.
     */
    @FXML
    private void showHistory() {
        viewContainer.getChildren().setAll(historyView);
        markActive(historyNavButton);
    }

    /**
     * Shows the about view.
     */
    @FXML
    private void showAbout() {
        viewContainer.getChildren().setAll(aboutView);
        markActive(aboutNavButton);
    }

    /**
     * Highlights the navigation button of the view currently displayed and
     * clears the highlight from the other ones.
     *
     * @param active the button to highlight
     */
    private void markActive(Button active) {
        downloadNavButton.getStyleClass().remove(ACTIVE_STYLE);
        historyNavButton.getStyleClass().remove(ACTIVE_STYLE);
        aboutNavButton.getStyleClass().remove(ACTIVE_STYLE);
        if (!active.getStyleClass().contains(ACTIVE_STYLE)) {
            active.getStyleClass().add(ACTIVE_STYLE);
        }
    }

    /**
     * Checks on a background thread whether yt-dlp and FFmpeg can be executed,
     * then shows the warning bar when at least one of them is missing.
     *
     * @param locator the locator used to run the version check
     */
    private void checkTools(BinaryLocator locator) {
        Thread checker = new Thread(() -> {
            boolean ytDlp = locator.isYtDlpAvailable();
            boolean ffmpeg = locator.isFfmpegAvailable();
            Platform.runLater(() -> showToolStatus(ytDlp, ffmpeg));
        }, "vidora-tool-check");
        checker.setDaemon(true);
        checker.start();
    }

    /**
     * Fills and reveals the warning bar, or keeps it hidden when both tools were
     * found.
     *
     * @param ytDlp  true when yt-dlp is available
     * @param ffmpeg true when FFmpeg is available
     */
    private void showToolStatus(boolean ytDlp, boolean ffmpeg) {
        List<String> missing = new ArrayList<>();
        if (!ytDlp) {
            missing.add("yt-dlp");
        }
        if (!ffmpeg) {
            missing.add("FFmpeg");
        }

        boolean hasWarning = !missing.isEmpty();
        if (hasWarning) {
            statusLabel.setText("Not found: " + String.join(" and ", missing)
                    + ". Download it, then add it to PATH or set its full path in "
                    + "the settings file of your user folder: .vidora/settings.json. "
                    + "See the About page for the download links.");
        }
        warningBar.setVisible(hasWarning);
        warningBar.setManaged(hasWarning);
    }
}