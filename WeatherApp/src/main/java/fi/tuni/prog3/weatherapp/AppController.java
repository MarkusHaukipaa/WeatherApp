package fi.tuni.prog3.weatherapp;

import javafx.scene.image.ImageView;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;

public class AppController {

    
    private WeatherApp weatherApp = new WeatherApp();
    private String searchLocation;
    private int temperature;
    
    @FXML
    private Label locationLabel;

    @FXML
    private TextField searchBar;

    @FXML
    private ImageView mainWeatherImage;

    @FXML
    private Label temperatureLabel;

    @FXML
    private void search(ActionEvent event) {    
        searchLocation = searchBar.getText();
        
        weatherApp.updateInfo(searchLocation);
        locationLabel.setText(weatherApp.getCityName());
        temperature = weatherApp.getTemperature();
        temperatureLabel.setText(Integer.toString(temperature) + "°C");
        setMainWeatherImage(weatherApp.getIconID());

    }

    @FXML
    private void setMainWeatherImage(String id){
        String stringUrl = "https://openweathermap.org/img/wn/"
                +id+ "@2x.png";
        
        Image image = new Image(stringUrl.toString());
        
        System.out.println(image.getHeight());
        mainWeatherImage.setImage(image);
        mainWeatherImage.setFitWidth(150);
        mainWeatherImage.setFitHeight(120);

    }
}
