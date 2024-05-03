package fi.tuni.prog3.weatherapp;

import javafx.scene.image.ImageView;

import java.util.ArrayList;

import com.google.gson.JsonArray;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;


import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventType;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Controller class responsible for managing the applications UI an interaction.
 * Handles actions sich as searching for weather information, updating UI elements and
 * managing favourite searches.
 */
public class AppController {

    private WeatherApp weatherApp = new WeatherApp();
    private String currentCity;
    private ArrayList<String> favorites = new ArrayList<>();
    int TimeLeap = 1;
    // Weather information labels
    @FXML
    private Label minTempLabel, maxTempLabel, weatherLabel, locationLabel, temperatureLabel, currentWeatherLabel,
            forecastLabel, forecastLabel1, forecastLabel2, forecastLabel3, forecastLabel4, forecastLabel5,
            forecastTime1, forecastTime2, forecastTime3, forecastTime4, forecastTime5, minTemp1, minTemp2,
            minTemp3, minTemp4, minTemp5, maxTemp1, maxTemp2, maxTemp3, maxTemp4, maxTemp5, mainWindLabel;

    // ImageViews for weather and sicons
    @FXML
    private ImageView mainWeatherImage, forecastImage1, forecastImage2, forecastImage3, forecastImage4,
            forecastImage5, mainWeatherWind;

    @FXML
    private TextField searchBar;

    @FXML
    private Button searchButton;

    @FXML
    private ImageView searchIcon;

    @FXML
    private MenuButton favouriteList;
    
    @FXML
    private Button BackTrackbutton;
    @FXML
    private Button ForwardTrackbutton;
    
    /**
     * Searches for weather information based on the location entered in the search bar.
     * @param event The action event triggered by the search button.
     */
    @FXML
    private void search(ActionEvent event) {
        String searchLocation = searchBar.getText().toLowerCase();
        
        if (searchLocation!= null) {
            updateWeatherInfo(searchLocation);
        }
    }

     /**
     * Searches for weather information for a favorite location.
     * @param favLocation The favorite location selected from the favorites list.
     */
    @FXML
    private void searchFavorite(String favLocation) {
        if (!favLocation.equals(currentCity)) {
            updateWeatherInfo(favLocation);
        }
    }

    /**
     * Adds the current location as a favorite to the favorites list.
     */
    @FXML
    private void addFavorite() {
        
        if(favorites.contains(currentCity) || currentCity == null){
            return;
        }
        
        String menuLocation = currentCity;
        MenuItem menuItem = new MenuItem(menuLocation);
        menuItem.setOnAction(event -> {searchFavorite(menuLocation);});
        favouriteList.getItems().add(menuItem);
        favorites.add(menuLocation);
    }

    /**
     * Updates weather information based on the provided location.
     * @param location The location for which weather information is to be updated.
     */
    @FXML
    private void updateWeatherInfo(String location) {
        weatherApp.updateInfo(location);
        currentCity = weatherApp.getCityName();

        if (currentCity == null) {
            return;
        }
        TimeLeap = 1;
        setLabels(currentCity, weatherApp.getWeatherDescription(), weatherApp.getCurrentTemp());
        setMainWeatherImage(weatherApp.getIconID(),weatherApp.getID());
        setMainWeatherWind();
        searchBar.clear();
        weatherApp.updateForecast();
        updateImages();
    }

    /**
     * Helper method for setting the weather information labels.
     * @param cityName name of the searched city.
     * @param weatherDesc description of the current weather condition.
     * @param temperature current temperature in Celsius.
     */
    @FXML
    private void setLabels(String cityName, String weatherDesc, int temperature) {

        locationLabel.setText(cityName);
        currentWeatherLabel.setText("Current Weather:");
        weatherLabel.setText(weatherDesc);

        // Temperature labels
        temperatureLabel.setText(Integer.toString(temperature) + "°C" );
        minTempLabel.setText("Min: " + Integer.toString(weatherApp.getMinTemp()) + "°C");
        maxTempLabel.setText("Max: " + Integer.toString(weatherApp.getMaxTemp()) + "°C");

        // Forecast labels 
        forecastLabel.setText("15h Forecast");
        mainWindLabel.setText(weatherApp.getWindSpeed() + " m/s");
    }
    
    /**
     * Helper method for setting the custom icons describing the weather condition.
     * @param id custom icon ID number.
     */
    @FXML
    private void setMainWeatherImage(String icon,int id){
        
        String timeOftheDay = icon.substring(2,3);
        String resource;
        System.out.println(id);
        if(id >= 502 && id <= 504 ){
            resource = "heavyRain" + timeOftheDay + ".png";
        }
        else if(id >= 601 && id <= 602 || id == 622 ){
            resource = "snow" + ".png";
        }
        else{resource = icon + ".png";}
        
        Image image  = new Image (getClass().getResourceAsStream(resource));
        
        mainWeatherImage.setImage(image);
        mainWeatherImage.setFitWidth(100);
        mainWeatherImage.setFitHeight(100);
    }

    /**
     * Helper method for setting a static wind indicator icon.
     */
    @FXML
    private void setMainWeatherWind(){
        
        Image image  = new Image (getClass().getResourceAsStream("wind.png"));
        
        mainWeatherWind.setImage(image);
        mainWeatherWind.setFitWidth(50);
        mainWeatherWind.setFitHeight(50);
    }

    
    /**
     * Adds time leap to the forecast. 
     */
    @FXML
    private void AddTimeLeap() {
        if(TimeLeap < 15){
            TimeLeap += 1;
            updateImages();
        }
    }
    /**
     * Remove time leap from the forecast. 
     */
       @FXML
    private void RemoveTimeLeap() {
        if(TimeLeap > 1){
            TimeLeap -= 1;
            updateImages();
        }
    }
    /**
     * Helper method for updating all the forecast icons. 
     * Iterates through the obtained forecast info to 15 hours from current weather.
     * 
     */
    @FXML
    private void updateImages() {

        JsonArray forecastInfo = weatherApp.getforecastInfo();
        for ( int i = 0; i <= 5; i++){
            String icon = forecastInfo.get(i+TimeLeap).
                    getAsJsonObject().get("weather").getAsJsonArray().get(0)
                    .getAsJsonObject().get("icon").getAsString();
                   
            int id = forecastInfo.get(i+TimeLeap).
                    getAsJsonObject().get("weather").getAsJsonArray().get(0)
                    .getAsJsonObject().get("id").getAsInt();
            
            setForecastImage(icon,id, i);
            
            String label = forecastInfo.get(i+TimeLeap).
                    getAsJsonObject().get("weather").getAsJsonArray().get(0)
                    .getAsJsonObject().get("main").getAsString();
                    setForecastLabel(label,i);

            String time = forecastInfo.get(i+TimeLeap).
                    getAsJsonObject().get("dt_txt").getAsString().substring(11,16);
                    setForecastTime(time, i);
            
            int tempMax = (int) (forecastInfo.get(i+TimeLeap).
                    getAsJsonObject().get("main").getAsJsonObject().get("temp_max").getAsDouble()-273.15);
            
            int tempMin = (int) (forecastInfo.get(i+TimeLeap).
                    getAsJsonObject().get("main").getAsJsonObject().get("temp_min").getAsDouble()-273.15);
                    setForecastTemp(tempMin,tempMax, i);
        }

    }

    /**
     * Helper method for setting each forecast image.
     * @param id weather status ID 
     * @param i number of iteration.
     */
    @FXML
    private void setForecastImage(String icon,int id, int i) {
        String timeOftheDay = icon.substring(2,3);
        String resource;
        if(id >= 502 && id <= 504 ){
            resource = "heavyRain" + timeOftheDay + ".png";
        }
        else if(id >= 601 && id <= 602 || id == 622 ){
            resource = "snow" + ".png";
        }
        else{resource = icon + ".png";}
        
        Image image  = new Image (getClass().getResourceAsStream(resource));
        
        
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
    
    /**
     * Helper method for setting each forecast label.
     * @param label weather label.
     * @param i number of iteration.
     */
    @FXML
    private void setForecastLabel(String label, int i) {
        
        switch (i) {
            case 0:
            forecastLabel1.setText(label);
            break;

            case 1:
            forecastLabel2.setText(label);
            break;

            case 2:
            forecastLabel3.setText(label);
            break;

            case 3:
            forecastLabel4.setText(label);
            break;

            case 4:
            forecastLabel5.setText(label);
            break;
        }

    }
    /**
     * Helper method for setting time for each corresponding forecast.
     * @param time forecast time.
     * @param i number of iteration.
     */
    @FXML
    private void setForecastTime(String time, int i) {
        
        switch (i) {
            case 0:
            forecastTime1.setText(time);
            break;

            case 1:
            forecastTime2.setText(time);
            break;

            case 2:
            forecastTime3.setText(time);
            break;

            case 3:
            forecastTime4.setText(time);
            break;

            case 4:
            forecastTime5.setText(time);
            break;
        }

    }

    /**
     * Helper method for setting minimum and maximum temperatures for each forecast.
     * @param tempMin minimum temperature.
     * @param tempMax maximum temperature.
     * @param i number of iteration.
     */
    @FXML
    private void setForecastTemp(int tempMin, int tempMax,int i) {
        
        switch (i) {
            case 0:
            minTemp1.setText("Min: " + tempMin +"°C");
            maxTemp1.setText("Max: " + tempMax +"°C");
            break;

            case 1:
                
            minTemp2.setText("Min: " + tempMin +"°C");
            maxTemp2.setText("Max: " + tempMax +"°C");
            break;

            case 2:
            minTemp3.setText("Min: " + tempMin +"°C");
            maxTemp3.setText("Max: " + tempMax +"°C");
            break;

            case 3:
            minTemp4.setText("Min: " + tempMin +"°C");
            maxTemp4.setText("Max: " + tempMax +"°C");
            break;

            case 4:
            minTemp5.setText("Min: " + tempMin +"°C");
            maxTemp5.setText("Max: " + tempMax +"°C");
            break;
        }

    }

    /**
     *  Saves the list of favourite locations to a file.
     */
    public void saveToFile(){
        favorites.add(currentCity);
        
        if(favorites.size()==1 && currentCity == null){
            return;
        }
        
        String data = favorites.toString().
                substring(1,favorites.toString().length()-1);
        try(BufferedWriter writer 
                = new BufferedWriter(new FileWriter("MemoryData.txt"))){
            
            writer.write(data);
            System.out.println("Data saved to file successfully.");
            writer.close();
            
        } catch (IOException e) {
            System.out.println("The file was not saved correctly");
        }
    }

    /**
     * Loads the list of favorite locations from a file upon the program start.
     */
    public void downloadState(){
        String data = readFromFile();
        if(data == null){
            return;
        }

        String[] memo = data.split(", ");
        searchFavorite(memo[memo.length-1]);

        for(int i = 0; i < memo.length-1;i++){
            String place = memo[i];
            MenuItem menuItem = new MenuItem(place);
            menuItem.setOnAction(event -> {searchFavorite(place);});
            favouriteList.getItems().add(menuItem);
            favorites.add(memo[i]);
        }
    }

    /**
     * Reads favorite locations from a file.
     * @return A string containing the favorite locations read from the file.
     */
    private String readFromFile(){
        
        String readData;
        try(BufferedReader reader 
                = new BufferedReader(new FileReader("MemoryData.txt"))){
            
            readData = reader.readLine();
            reader.close();
            System.out.println("Data read from file successfully.");
            return readData;
            
        } catch (IOException e) {
            System.out.println("You have not saved progress");
            return null;
        }
    }
}
