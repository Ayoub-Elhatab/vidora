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

/**
 * Holds the single instance of every service used by the application and wires
 * them together. Controllers receive the context and never build services
 * themselves.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class AppContext {

    private final SettingsService settingsService;
    private final HistoryService historyService;
    private final BinaryLocator binaryLocator;
    private final VideoInfoService videoInfoService;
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

    private void recordInHistory(DownloadItem item) {
        historyService.add(HistoryEntry.of(item));
    }

    /**
     * @return the settings service
     */
    public SettingsService getSettingsService() {
        return settingsService;
    }

    /**
     * @return the download history service
     */
    public HistoryService getHistoryService() {
        return historyService;
    }

    /**
     * @return the locator for the yt-dlp and FFmpeg executables
     */
    public BinaryLocator getBinaryLocator() {
        return binaryLocator;
    }

    /**
     * @return the service used to read video metadata
     */
    public VideoInfoService getVideoInfoService() {
        return videoInfoService;
    }

    /**
     * @return the service that runs and tracks downloads
     */
    public DownloadService getDownloadService() {
        return downloadService;
    }

    /**
     * Cancels running downloads and stops the background executor.
     */
    public void shutdown() {
        downloadService.shutdown();
    }
}
