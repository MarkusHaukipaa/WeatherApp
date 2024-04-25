package fi.tuni.prog3.weatherapp;

import java.io.IOException;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * JavaFX Weather Application.
 */
public class WeatherApp extends Application {
    
    // Initialize App stage
    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(WeatherApp.class.getResource("weatherapp.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 500, 600);
        AppController controller = (AppController) fxmlLoader.getController();
        stage.setScene(scene);
        stage.setTitle("WeatherApp");
        stage.setResizable(false);
        stage.show();

    }

    public static void main(String[] args) {
        launch();
    }

    
}
