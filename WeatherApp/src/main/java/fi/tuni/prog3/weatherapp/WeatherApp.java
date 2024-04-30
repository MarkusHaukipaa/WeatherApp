package fi.tuni.prog3.weatherapp;

import java.io.IOException;
import java.util.ArrayList;

import javafx.scene.image.ImageView;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedWriter;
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
 */
public class WeatherApp extends Application {
    
    private GetAPI api = new GetAPI();

    private JsonArray forecastInfo;
    private String cityName;
    private double latitude;
    private double longitude;
    private String weatherDescription;
    private String dataToSave = "Something";

    private ArrayList<ImageView> forecastImageArray = new ArrayList<>();
    private String iconID;

    public int getCurrentTemp() {
        return api.getCurrentTemp();
    }

    public int getMinTemp() {
        return api.getMinTemp();
    }

    public int getMaxTemp() {
        return api.getMaxTemp();
    }
    public double getWindSpeed(){
        return api.getWindSpeed();
    }
    public String getCityName() {
        return cityName;
    }
    public String getIconID() {
        return iconID;
    }

    public JsonArray getforecastInfo() {
        return forecastInfo;
    }

    public String getWeatherDescription() {
        formatString();
        return weatherDescription;
    }

    // Initialize App 
    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(WeatherApp.class.getResource("weatherapp.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 500, 600);
        AppController controller = (AppController) fxmlLoader.getController();
        stage.setScene(scene);
        stage.setTitle("WeatherApp");
        stage.setResizable(false);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {saveToFile();}));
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
        
        iconID = id.substring(1, id.length() - 1);
        weatherDescription = weatherObject.get("description").toString().replace("\"", "");
        
            
    }

    public void updateForecast() {

        JsonObject forecastObject = JsonParser.
                parseString(api.getForecast(latitude,longitude)).getAsJsonObject();

        forecastInfo = forecastObject.get("list").getAsJsonArray();
        
    }
    
    private void saveToFile(){
        try(BufferedWriter writer = new BufferedWriter(new FileWriter
        ((getClass().getResourceAsStream("MemoryData.txt")).toString()))){
            writer.write("something to wWrire");
            System.out.println("Data saved to file successfully.");
            writer.close();
        } catch (IOException e) {
            System.out.println("An error occurred while saving data to file.");
            e.printStackTrace();
        }
    }
    // Capitalize the first letters of weather string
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
