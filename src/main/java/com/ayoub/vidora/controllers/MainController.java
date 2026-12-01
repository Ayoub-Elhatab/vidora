package com.ayoub.vidora.controllers;


import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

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


    public void init() {

    }

    /**
     * Shows the download view.
     */
    @FXML
    private void showDownloads() {

    }

    /**
     * Shows the history view.
     */
    @FXML
    private void showHistory() {

    }
}
