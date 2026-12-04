package com.ayoub.vidora.controllers;


import com.ayoub.vidora.utils.DesktopUtils;
import com.ayoub.vidora.utils.Dialogs;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Hyperlink;
import java.io.IOException;

/**
 * Opens the links of the about page in the default browser.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class AboutController {

    /**
     * Opens the address written on the clicked link.
     *
     * @param event the action of the hyperlink, whose text is the address
     */
    @FXML
    private void openLink(ActionEvent event) {
        Hyperlink link = (Hyperlink) event.getSource();
        try {
            DesktopUtils.openUrl(link.getText());
        } catch (IOException ex) {
            Dialogs.error("Unable to open the link", ex.getMessage());
        }
    }
}