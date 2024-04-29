package fi.tuni.prog3.weatherapp;

import javafx.scene.image.ImageView;

import java.util.ArrayList;

import com.google.gson.JsonArray;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;

public class AppController {

    private WeatherApp weatherApp = new WeatherApp();

    private ArrayList <Label> forecastLabelArray = new ArrayList<>();
    private String searchLocation;
    private int temperature;
    
    @FXML
    private Label minTempLabel;

    @FXML
    private Label maxTempLabel;

    @FXML
    private Label weatherLabel;

    @FXML
    private Label locationLabel;

    @FXML
    private TextField searchBar;

    @FXML
    private Button searchButton;

    @FXML
    private ImageView mainWeatherImage;

    @FXML
    private Label temperatureLabel;

    @FXML
    private Label currentWeatherLabel;

    @FXML
    private Label forecastLabel;

    @FXML
    private ImageView forecastImage1;

    @FXML
    private ImageView forecastImage2;

    @FXML
    private ImageView forecastImage3;

    @FXML
    private ImageView forecastImage4;

    @FXML
    private ImageView forecastImage5;

    @FXML
    private Label forecastLabel1;

    @FXML
    private Label forecastLabel2;

    @FXML
    private Label forecastLabel3;

    @FXML
    private Label forecastLabel4;

    @FXML
    private Label forecastLabel5;

    @FXML
    private void search(ActionEvent event) {    
        searchLocation = searchBar.getText().toLowerCase();
        weatherApp.updateInfo(searchLocation);

        String cityName = weatherApp.getCityName();
        String weatherDesc = weatherApp.getWeatherDescription();

        if (cityName!= null) {
            searchBar.clear();
            temperature = weatherApp.getCurrentTemp();
            setLabels(cityName, weatherDesc, temperature); 
            weatherApp.updateForecast();
            
            setMainWeatherImage(weatherApp.getIconID());         
            updateImages();
        }
    }

    @FXML
    private void setMainWeatherImage(String id){
        String stringUrl = "https://openweathermap.org/img/wn/"
                +id+ "@2x.png";
        
        Image image = new Image(stringUrl.toString());
        
        mainWeatherImage.setImage(image);
        mainWeatherImage.setFitWidth(150);
        mainWeatherImage.setFitHeight(120);

    }

    private void updateImages() {

        JsonArray forecastInfo = weatherApp.getforecastInfo();
        ArrayList<ImageView> forecastImageArray = weatherApp.getImageArray();

        for ( int i = 0; i < forecastImageArray.size();i++){
            String icon = forecastInfo.get(i).
                    getAsJsonObject().get("weather").getAsJsonArray().get(0)
                    .getAsJsonObject().get("icon").getAsString();

            setForecastImage(icon, i);
            System.out.println(icon);
        }

    }

    @FXML
    private void setForecastImage(String id, int i) {
        String stringUrl = "https://openweathermap.org/img/wn/"
                +id+ "@2x.png";
        
        Image image = new Image(stringUrl);

        switch (i) {
            case 0:
            forecastImage1.setImage(image);
            
            break;

            case 1:
            forecastImage2.setImage(image);
            break;

            case 2:
            forecastImage3.setImage(image);
            break;

            case 3:
            forecastImage4.setImage(image);
            break;

            case 4:
            forecastImage5.setImage(image);
            break;
        }

    }

    private void setLabels(String cityName, String weatherDesc, int temperature) {

        locationLabel.setText(cityName);
        currentWeatherLabel.setText("Current Weather:");
        
        weatherLabel.setText(weatherDesc);
        // Temperature labels
        temperatureLabel.setText(Integer.toString(temperature) + "°C" );
        minTempLabel.setText("Min: " + Integer.toString(weatherApp.getMinTemp()) + "°C");
        maxTempLabel.setText("Max: " + Integer.toString(weatherApp.getMaxTemp()) + "°C");

        // Forecast labels 
        forecastLabel.setText("24h Forecast");
    }
}
