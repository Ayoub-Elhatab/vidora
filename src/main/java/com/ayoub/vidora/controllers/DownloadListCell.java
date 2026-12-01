package com.ayoub.vidora.controllers;


import com.ayoub.vidora.models.DownloadItem;
import com.ayoub.vidora.services.DownloadService;
import com.ayoub.vidora.utils.ViewLoader;
import javafx.scene.Parent;
import javafx.scene.control.ListCell;

/**
 * List cell that renders a {@link DownloadItem} with the download cell view.
 * The view is loaded once per cell and reused while the list scrolls.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class DownloadListCell extends ListCell<DownloadItem> {

    private static final String CELL_VIEW = "/fxml/DownloadItemCell.fxml";

    private final Parent root;
    private final DownloadItemCellController controller;

    /**
     * @param downloadService passed to the cell controller for cancel and remove
     */
    public DownloadListCell(DownloadService downloadService) {
        ViewLoader.Loaded<DownloadItemCellController> loaded = ViewLoader.load(CELL_VIEW);
        this.root = loaded.root();
        this.controller = loaded.controller();
        this.controller.init(downloadService);
    }

    /**
     * Binds the reusable cell view to the item of this row.
     *
     * @param item the download to display, null for an empty row
     * @param empty true when the row holds no item
     */
    @Override
    protected void updateItem(DownloadItem item, boolean empty) {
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
