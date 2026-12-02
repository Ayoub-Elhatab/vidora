package com.ayoub.vidora.controllers;


import com.ayoub.vidora.models.HistoryEntry;
import com.ayoub.vidora.services.HistoryService;
import com.ayoub.vidora.utils.ViewLoader;
import javafx.scene.Parent;
import javafx.scene.control.ListCell;

/**
 * List cell that renders a {@link HistoryEntry} with the history cell view.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class HistoryListCell extends ListCell<HistoryEntry> {

    private static final String CELL_VIEW = "/fxml/HistoryItemCell.fxml";

    private final Parent root;
    private final HistoryItemCellController controller;

    /**
     * @param historyService passed to the cell controller so entries can be removed
     */
    public HistoryListCell(HistoryService historyService) {
        ViewLoader.Loaded<HistoryItemCellController> loaded = ViewLoader.load(CELL_VIEW);
        this.root = loaded.root();
        this.controller = loaded.controller();
        this.controller.init(historyService);
    }

    /**
     * Binds the reusable cell view to the entry of this row.
     *
     * @param item the history entry to display, null for an empty row
     * @param empty true when the row holds no item
     */
    @Override
    protected void updateItem(HistoryEntry item, boolean empty) {
        super.updateItem(item, empty);
        setText(null);
        if (empty || item == null) {
            controller.clear();
            setGraphic(null);
        } else {
            controller.show(item);
            setGraphic(root);
        }
    }
}
