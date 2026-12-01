package com.ayoub.vidora.services;


import com.ayoub.vidora.dtos.DownloadRequest;
import com.ayoub.vidora.enums.DownloadStatus;
import com.ayoub.vidora.models.DownloadItem;
import com.ayoub.vidora.utils.BinaryLocator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import lombok.Setter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Queues downloads, runs them on a bounded pool of background threads and keeps
 * the observable list the download manager displays.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class DownloadService {

    private static final int MAX_CONCURRENT_DOWNLOADS = 3;

    private final BinaryLocator binaryLocator;
    private final ExecutorService executor;
    private final Map<String, DownloadJob> jobs = new ConcurrentHashMap<>();

    /** Observable list of downloads, newest first. */
    @Getter
    private final ObservableList<DownloadItem> items = FXCollections.observableArrayList();

    /** Called on the JavaFX thread once a download completes successfully. */
    @Setter
    private Consumer<DownloadItem> onCompleted;

    /**
     * @param binaryLocator used by every job to find yt-dlp and FFmpeg
     */
    public DownloadService(BinaryLocator binaryLocator) {
        this.binaryLocator = binaryLocator;
        this.executor = Executors.newFixedThreadPool(MAX_CONCURRENT_DOWNLOADS, namedDaemonFactory());
    }

    /**
     * Creates a download, adds it to the list and queues it for execution.
     *
     * @param request the download to run
     * @return the item tracking the download
     */
    public DownloadItem enqueue(DownloadRequest request) {
        DownloadItem item = new DownloadItem(request);
        DownloadJob job = new DownloadJob(item, binaryLocator, this::notifyCompleted);
        jobs.put(item.getId(), job);
        items.add(0, item);
        executor.execute(job);
        return item;
    }

    /**
     * Cancels a running or queued download.
     *
     * @param item the download to stop
     */
    public void cancel(DownloadItem item) {
        DownloadJob job = jobs.get(item.getId());
        if (job != null) {
            job.cancel();
        }
    }

    /**
     * Removes a download from the list, cancelling it first when it is active.
     *
     * @param item the download to remove
     */
    public void remove(DownloadItem item) {
        if (item.getStatus().isActive()) {
            cancel(item);
        }
        jobs.remove(item.getId());
        items.remove(item);
    }

    /**
     * Removes every download that is no longer active.
     */
    public void clearFinished() {
        items.removeIf(item -> {
            boolean finished = !item.getStatus().isActive();
            if (finished) {
                jobs.remove(item.getId());
            }
            return finished;
        });
    }

    /**
     * Cancels every active download and stops the executor.
     */
    public void shutdown() {
        items.stream()
                .filter(item -> item.getStatus().isActive())
                .forEach(this::cancel);
        executor.shutdownNow();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Forgets the finished job and forwards the item to the completion callback.
     *
     * @param item the download that just completed
     */
    private void notifyCompleted(DownloadItem item) {
        jobs.remove(item.getId());
        if (onCompleted != null) {
            onCompleted.accept(item);
        }
    }

    /**
     * Builds the factory used by the download executor.
     *
     * @return a factory producing named daemon threads so they never keep the
     *         application alive
     */
    private ThreadFactory namedDaemonFactory() {
        return runnable -> {
            Thread thread = new Thread(runnable, "vidora-download");
            thread.setDaemon(true);
            return thread;
        };
    }

    /**
     * Counts the downloads that are still running or queued.
     *
     * @return the number of active downloads
     */
    public long countActive() {
        return items.stream()
                .map(DownloadItem::getStatus)
                .filter(DownloadStatus::isActive)
                .count();
    }
}
