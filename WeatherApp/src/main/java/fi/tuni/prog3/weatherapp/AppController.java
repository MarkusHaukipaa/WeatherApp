package fi.tuni.prog3.weatherapp;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class AppController {

    private String searchLocation;
    
    @FXML
    private Label locationLabel;

    @FXML
    private TextField searchBar;

    @FXML
    private void search(ActionEvent event) {
        searchLocation = searchBar.getText();
        System.out.println(searchLocation);
        locationLabel.setText(searchLocation.toUpperCase());
        searchBar.clear();
    }

    @FXML
    private void quitApplication(ActionEvent event) {
        Platform.exit();
    }
}
