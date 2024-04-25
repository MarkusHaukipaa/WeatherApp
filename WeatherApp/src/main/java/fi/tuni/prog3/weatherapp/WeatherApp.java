package fi.tuni.prog3.weatherapp;

import java.io.IOException;
import java.util.ArrayList;

import javax.swing.text.html.ImageView;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * JavaFX Weather Application.
 */
public class WeatherApp extends Application {
    
    private GetAPI api = new GetAPI();

    private String cityName;
    private double latitude;
    private double longitude;

    private ArrayList<ImageView> forecastImageArray = new ArrayList<>();
    private String iconID;

    public int getTemperature() {
        return api.getTemperature();
    }

    public String getCityName() {
        return cityName;
    }
    public String getIconID() {
        return iconID;
    }
    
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

    public void updateInfo(String locationName){
        
        String locationData = api.lookUpLocation(locationName);
        
        if (locationData == null) {
        return;
    }

        String[] loc = locationData.split(":");
        String city = loc[0].replace("\"", "");
        double lat = Double.parseDouble(loc[1]);
        double lon = Double.parseDouble(loc[2]);
        System.out.println(city);

        cityName = city;
        latitude = lat;
        longitude = lon;

        JsonObject weatherObject = JsonParser.
                parseString(api.getCurrentWeather(lat,lon)).getAsJsonObject();

        String id = weatherObject.get("icon").toString();
        
        iconID = id.substring(1, id.length()-1);
            
    }

    public void updateForecast() {
        JsonObject forecastObject = JsonParser.
                parseString(api.getForecast(latitude,longitude)).getAsJsonObject();

        JsonArray forecastInfo = forecastObject.get("list").getAsJsonArray();

        for ( int i = 0; i < forecastImageArray.size();i++){
            String icon = forecastInfo.get(i).
                    getAsJsonObject().get("weather").getAsJsonArray().get(0)
                    .getAsJsonObject().get("icon").getAsString();
        }
    }

    

    




   
    


    
}
