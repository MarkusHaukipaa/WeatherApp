package fi.tuni.prog3.weatherapp;

import java.io.IOException;
import java.util.ArrayList;

import javafx.scene.image.ImageView;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * JavaFX Weather Application.
 * This class represents the main application class for the weather app.
 */
public class WeatherApp extends Application {
    
    private GetAPI api = new GetAPI();

    private JsonArray forecastInfo;
    private String cityName;
    private double latitude;
    private double longitude;
    private String weatherDescription;
    private String iconID;
    private int weatherID;

    /**
     * Get the current temperature.
     * @return The current temperature.
     */
    public int getCurrentTemp() {
        return api.getCurrentTemp();
    }

     /**
     * Get the minimum temperature.
     * @return The minimum temperature.
     */
    public int getMinTemp() {
        return api.getMinTemp();
    }

     /**
     * Get the maximum temperature.
     * @return The maximum temperature.
     */
    public int getMaxTemp() {
        return api.getMaxTemp();
    }

    /**
     * Get the wind speed.
     * @return The wind speed.
     */
    public double getWindSpeed(){
        return api.getWindSpeed();
    }

    /**
     * Get the city Name.
     * @return City name.
     */
    public String getCityName() {
        return cityName;
    }
    /**
    * Get the icon ID.
    * @return icon ID.
    */
    public String getIconID() {
        return iconID;
    }
     /**
    * Get the ID of the type of weather
    * @return ID.
    */
    public int getID() {
        return weatherID;
    }
    /**
    * Get the forecast info in a JsonArray.
    * @return forecast info.
    */
    public JsonArray getforecastInfo() {
        return forecastInfo;
    }
    /**
    * Get the weather description
    * @return weather description.
    */
    public String getWeatherDescription() {
        formatString();
        return weatherDescription;
    }

    /**
    * Initilize the app and the GUI and adds shutdown hook to save state.
    * @param stage
    */
    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(WeatherApp.class.getResource("weatherapp.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 500, 600);
        AppController controller = (AppController) fxmlLoader.getController();
        stage.setScene(scene);
        stage.setTitle("WeatherApp");
        stage.setResizable(false);
        controller.downloadState();
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                controller.saveToFile();
            }
        });
        stage.show();

    }

    
    /**
     * The main method, launches the application.
     * @param args The command line arguments.
     */
    public static void main(String[] args) {
        launch();
    }

    /**
     * Updates weather information based on the provided location name.
     * @param locationName The name of the city location.
     */
    public void updateInfo(String locationName){
        
        String locationData = api.lookUpLocation(locationName);
        
        if (locationData == null) {
        return;
    }

        String[] loc = locationData.split(":");
        String city = loc[0].replace("\"", "");
        double lat = Double.parseDouble(loc[1]);
        double lon = Double.parseDouble(loc[2]);

        cityName = city;
        latitude = lat;
        longitude = lon;

        JsonObject weatherObject = JsonParser.
                parseString(api.getCurrentWeather(lat,lon)).getAsJsonObject();

        String icon = weatherObject.get("icon").toString();
        int id = weatherObject.get("id").getAsInt();
        
        weatherID = id;
        iconID = icon.substring(1, icon.length() - 1);
        weatherDescription = weatherObject.get("description").toString().replace("\"", "");
            
    }

    /**
     * Updates the forecast information based on the current latitude and longitude.
     */
    public void updateForecast() {

        JsonObject forecastObject = JsonParser.
                parseString(api.getForecast(latitude,longitude)).getAsJsonObject();

        forecastInfo = forecastObject.get("list").getAsJsonArray();
        
    }
    
    /**
     * Helper method for formatting weather description.
     * Capitalizes the first letter of each word. 
     */
    private void formatString() {
        String[] words = weatherDescription.split(" ");
        StringBuilder sb = new StringBuilder();

        for (String word : words) {
            String cap = word.substring(0,1).toUpperCase() + word.substring(1);
            sb.append(cap + " ");
        }
        weatherDescription = sb.toString().trim();
    }
}
