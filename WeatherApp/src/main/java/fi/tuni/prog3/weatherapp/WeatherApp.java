package fi.tuni.prog3.weatherapp;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX Weather Application.
 */
public class WeatherApp extends Application {

    
    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(WeatherApp.class.getResource("weatherapp.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 500, 600);
        stage.setScene(scene);
        stage.setTitle("WeatherApp");
        stage.show();

    }

    public static void main(String[] args) {
        launch();
    }

}