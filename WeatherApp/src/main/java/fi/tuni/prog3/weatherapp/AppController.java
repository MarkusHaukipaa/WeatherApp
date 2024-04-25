package fi.tuni.prog3.weatherapp;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class AppController {

    @FXML
    private void quitApplication(ActionEvent event) {
        Platform.exit();
    }
}
