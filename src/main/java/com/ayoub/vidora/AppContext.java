package com.ayoub.vidora;

import com.ayoub.vidora.models.DownloadItem;
import com.ayoub.vidora.models.HistoryEntry;
import com.ayoub.vidora.repositories.HistoryRepository;
import com.ayoub.vidora.repositories.SettingsRepository;
import com.ayoub.vidora.services.DownloadService;
import com.ayoub.vidora.services.HistoryService;
import com.ayoub.vidora.services.SettingsService;
import com.ayoub.vidora.services.VideoInfoService;
import com.ayoub.vidora.utils.BinaryLocator;
import lombok.Getter;

/**
 * Holds the single instance of every service used by the application and wires
 * them together. Controllers receive the context and never build services
 * themselves.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
@Getter
public class AppContext {

    /** Reads and stores the user settings. */
    private final SettingsService settingsService;

    /** Holds the download history shown by the history view. */
    private final HistoryService historyService;

    /** Locates the yt-dlp and FFmpeg executables. */
    private final BinaryLocator binaryLocator;

    /** Reads video metadata with yt-dlp. */
    private final VideoInfoService videoInfoService;

    /** Runs and tracks the downloads. */
    private final DownloadService downloadService;

    /**
     * Creates the services and connects completed downloads to the history.
     */
    public AppContext() {
        this.settingsService = new SettingsService(new SettingsRepository());
        this.historyService = new HistoryService(new HistoryRepository());
        this.binaryLocator = new BinaryLocator(settingsService);
        this.videoInfoService = new VideoInfoService(binaryLocator);
        this.downloadService = new DownloadService(binaryLocator);
        this.downloadService.setOnCompleted(this::recordInHistory);
    }

    /**
     * Appends a finished download to the history.
     *
     * @param item the download that just completed
     */
    private void recordInHistory(DownloadItem item) {
        historyService.add(HistoryEntry.of(item));
    }

    /**
     * Cancels running downloads and stops the background executor.
     */
    public void shutdown() {
        downloadService.shutdown();
    }
}