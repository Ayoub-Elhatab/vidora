package com.ayoub.vidora.controllers;


import com.ayoub.vidora.AppContext;
import com.ayoub.vidora.models.HistoryEntry;
import com.ayoub.vidora.services.HistoryService;
import com.ayoub.vidora.utils.Dialogs;
import com.ayoub.vidora.utils.EmptyState;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

/**
 * Shows the download history and lets the user open or remove past downloads.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class HistoryController {

    @FXML
    private ListView<HistoryEntry> historyList;

    private HistoryService historyService;

    /**
     * Wires the view to the history service.
     *
     * @param context the application context holding every service
     */
    public void init(AppContext context) {
        this.historyService = context.getHistoryService();
        historyList.setItems(historyService.getEntries());
        historyList.setPlaceholder(EmptyState.of("fas-history", "No downloads recorded yet."));
        historyList.setCellFactory(list -> new HistoryListCell(historyService));
    }

    /**
     * Clears the whole history after confirmation.
     */
    @FXML
    private void clearHistory() {
        if (historyService.getEntries().isEmpty()) {
            return;
        }
        boolean confirmed = Dialogs.confirm("Clear history",
                "Remove every entry from the download history? The downloaded files are kept.");
        if (confirmed) {
            historyService.clear();
        }
    }
}
