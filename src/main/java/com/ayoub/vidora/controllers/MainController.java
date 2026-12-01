package com.ayoub.vidora.controllers;


import com.ayoub.vidora.AppContext;
import com.ayoub.vidora.utils.BinaryLocator;
import com.ayoub.vidora.utils.ViewLoader;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import java.util.ArrayList;
import java.util.List;

/**
 * Hosts the application shell: the header navigation, the content area and the
 * status bar.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class MainController {

    private static final String DOWNLOAD_VIEW = "/fxml/DownloadView.fxml";
    private static final String HISTORY_VIEW = "/fxml/HistoryView.fxml";
    private static final String ACTIVE_STYLE = "nav-button-active";

    @FXML private StackPane viewContainer;
    @FXML private Button downloadNavButton;
    @FXML private Button historyNavButton;
    @FXML private Label statusLabel;

    private Parent downloadView;
    private Parent historyView;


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

        viewContainer.getChildren().setAll(downloadView);
        markActive(downloadNavButton);

        statusLabel.setText("Checking yt-dlp and FFmpeg...");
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

    private void markActive(Button active) {
        downloadNavButton.getStyleClass().remove(ACTIVE_STYLE);
        historyNavButton.getStyleClass().remove(ACTIVE_STYLE);
        if (!active.getStyleClass().contains(ACTIVE_STYLE)) {
            active.getStyleClass().add(ACTIVE_STYLE);
        }
    }

    private void checkTools(BinaryLocator locator) {
        Thread checker = new Thread(() -> {
            boolean ytDlp = locator.isYtDlpAvailable();
            boolean ffmpeg = locator.isFfmpegAvailable();
            Platform.runLater(() -> statusLabel.setText(buildToolStatus(ytDlp, ffmpeg)));
        }, "vidora-tool-check");
        checker.setDaemon(true);
        checker.start();
    }

    private String buildToolStatus(boolean ytDlp, boolean ffmpeg) {
        List<String> missing = new ArrayList<>();
        if (!ytDlp) {
            missing.add("yt-dlp");
        }
        if (!ffmpeg) {
            missing.add("FFmpeg");
        }
        if (missing.isEmpty()) {
            return "yt-dlp and FFmpeg detected. Ready.";
        }
        return "Not found: " + String.join(" and ", missing)
                + ". Install it, add it to PATH or place it in the bin folder next to Vidora.";
    }
}
