package com.ayoub.vidora.controllers;


import com.ayoub.vidora.AppContext;
import com.ayoub.vidora.dtos.DownloadRequest;
import com.ayoub.vidora.enums.OutputFormat;
import com.ayoub.vidora.models.DownloadItem;
import com.ayoub.vidora.models.QualityOption;
import com.ayoub.vidora.models.VideoFormat;
import com.ayoub.vidora.models.VideoInfo;
import com.ayoub.vidora.services.DownloadService;
import com.ayoub.vidora.services.SettingsService;
import com.ayoub.vidora.services.VideoInfoService;
import com.ayoub.vidora.utils.Dialogs;
import com.ayoub.vidora.utils.EmptyState;
import com.ayoub.vidora.utils.FormatUtils;
import com.ayoub.vidora.utils.UrlValidator;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Window;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Drives the download view: URL fetching, option selection and the download
 * manager list. All long running work is delegated to the services.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class DownloadController {

    @FXML private TextField urlField;
    @FXML private Button fetchButton;
    @FXML private HBox previewBox;
    @FXML private ImageView thumbnailView;
    @FXML private Label videoTitleLabel;
    @FXML private Label channelLabel;
    @FXML private Label durationLabel;
    @FXML private ComboBox<QualityOption> qualityCombo;
    @FXML private ComboBox<OutputFormat> formatCombo;
    @FXML private TextField destinationField;
    @FXML private Button downloadButton;
    @FXML private ListView<DownloadItem> downloadList;

    private VideoInfoService videoInfoService;
    private DownloadService downloadService;
    private SettingsService settingsService;
    private VideoInfo currentVideo;

    /**
     * Wires the view to the application services.
     *
     * @param context the application context holding every service
     */
    public void init(AppContext context) {
        this.videoInfoService = context.getVideoInfoService();
        this.downloadService = context.getDownloadService();
        this.settingsService = context.getSettingsService();

        formatCombo.getItems().setAll(OutputFormat.values());
        formatCombo.setValue(settingsService.get().resolveOutputFormat());
        formatCombo.valueProperty().addListener((observable, old, selected) -> applyFormat(selected));
        applyFormat(formatCombo.getValue());

        qualityCombo.getItems().setAll(QualityOption.best());
        qualityCombo.setValue(QualityOption.best());

        destinationField.setText(settingsService.resolveDownloadDirectory().toString());

        downloadList.setItems(downloadService.getItems());
        downloadList.setPlaceholder(EmptyState.of("fas-download", "No downloads yet."));
        downloadList.setCellFactory(list -> new DownloadListCell(downloadService));

        urlField.setOnAction(event -> fetchVideoInfo());
    }

    /**
     * Disables the quality combo box for audio only formats, where the video
     * resolution has no meaning.
     *
     * @param format the format currently selected, may be null
     */
    private void applyFormat(OutputFormat format) {
        boolean audioOnly = format != null && format.isAudioOnly();
        qualityCombo.setDisable(audioOnly);
    }

    /**
     * Reads the video metadata for the URL currently entered.
     */
    @FXML
    private void fetchVideoInfo() {
        String url = urlField.getText() == null ? "" : urlField.getText().trim();
        if (!UrlValidator.isSupportedUrl(url)) {
            Dialogs.error("Invalid URL",
                    "Enter a video URL starting with http or https, for example a YouTube, "
                            + "TikTok, Instagram or X link.");
            return;
        }

        setFetching(true);
        Task<VideoInfo> task = new Task<>() {
            /**
             * Runs the yt-dlp metadata lookup off the JavaFX thread.
             *
             * @return the parsed video information
             * @throws Exception when yt-dlp fails or its output cannot be read
             */
            @Override
            protected VideoInfo call() throws Exception {
                return videoInfoService.fetch(url);
            }
        };
        task.setOnSucceeded(event -> {
            setFetching(false);
            showVideo(task.getValue());
        });
        task.setOnFailed(event -> {
            setFetching(false);
            Throwable error = task.getException();
            Dialogs.error("Unable to read the video",
                    error == null ? "yt-dlp did not return any information." : error.getMessage());
        });

        Thread worker = new Thread(task, "vidora-fetch-info");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Locks the URL field and the fetch button while a lookup is running.
     *
     * @param fetching true while yt-dlp is being queried
     */
    private void setFetching(boolean fetching) {
        fetchButton.setDisable(fetching);
        fetchButton.setText(fetching ? "Fetching..." : "Fetch");
        urlField.setDisable(fetching);
    }

    /**
     * Fills the preview, rebuilds the quality list from the formats the video
     * offers and enables the download button. Links that carry no video track,
     * such as photo posts, are refused instead.
     *
     * @param info the metadata returned by yt-dlp
     */
    private void showVideo(VideoInfo info) {
        boolean hasVideo = info.getFormats().stream().anyMatch(VideoFormat::hasVideo);
        if (!hasVideo) {
            Dialogs.error("No video in this link",
                    "Vidora downloads video and audio. This link appears to contain only images.");
            return;
        }

        currentVideo = info;

        videoTitleLabel.setText(info.getTitle());
        channelLabel.setText(info.getChannel());
        loadThumbnail(info.getThumbnailUrl());

        // Several sites report no duration, the label is hidden rather than showing 00:00.
        boolean hasDuration = info.getDurationSeconds() > 0;
        durationLabel.setText("Duration " + FormatUtils.formatDuration(info.getDurationSeconds()));
        durationLabel.setVisible(hasDuration);
        durationLabel.setManaged(hasDuration);

        List<QualityOption> options = new ArrayList<>();
        options.add(QualityOption.best());
        info.getAvailableHeights().forEach(height -> options.add(QualityOption.of(height)));
        qualityCombo.getItems().setAll(options);
        qualityCombo.setValue(options.size() > 1 ? options.get(1) : QualityOption.best());

        previewBox.setVisible(true);
        previewBox.setManaged(true);
        downloadButton.setDisable(false);
    }

    /**
     * Loads the thumbnail in the background, clearing the image view when the
     * video has no thumbnail.
     *
     * @param url the absolute thumbnail URL, may be null or blank
     */
    private void loadThumbnail(String url) {
        if (url == null || url.isBlank()) {
            thumbnailView.setImage(null);
            return;
        }
        thumbnailView.setImage(new Image(url, 176, 99, true, true, true));
    }

    /**
     * Lets the user pick the destination directory.
     */
    @FXML
    private void chooseDestination() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select the download folder");
        Path current = Paths.get(destinationField.getText());
        if (Files.isDirectory(current)) {
            chooser.setInitialDirectory(current.toFile());
        }

        Window window = destinationField.getScene().getWindow();
        File selected = chooser.showDialog(window);
        if (selected != null) {
            destinationField.setText(selected.getAbsolutePath());
            settingsService.rememberDownloadDirectory(selected.toPath());
        }
    }

    /**
     * Queues a download with the currently selected options.
     */
    @FXML
    private void startDownload() {
        if (currentVideo == null) {
            Dialogs.error("No video selected", "Fetch a video before starting a download.");
            return;
        }
        Path destination = Paths.get(destinationField.getText());
        if (!Files.isDirectory(destination)) {
            Dialogs.error("Invalid folder", "The selected download folder does not exist.");
            return;
        }

        OutputFormat format = formatCombo.getValue();
        QualityOption quality = format.isAudioOnly()
                ? QualityOption.best()
                : qualityCombo.getValue();

        DownloadRequest request = new DownloadRequest(
                currentVideo.getWebpageUrl().isBlank() ? urlField.getText().trim() : currentVideo.getWebpageUrl(),
                currentVideo.getTitle(),
                quality == null ? QualityOption.best() : quality,
                format,
                destination);

        settingsService.rememberDownloadDirectory(destination);
        settingsService.rememberOutputFormat(format);
        downloadService.enqueue(request);
    }

    /**
     * Removes finished downloads from the list.
     */
    @FXML
    private void clearFinished() {
        downloadService.clearFinished();
    }



}
