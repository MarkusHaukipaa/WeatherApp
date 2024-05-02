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


public class AppController {

    private WeatherApp weatherApp = new WeatherApp();
    private String searchLocation;
    private int temperature;
    private String currentCity;
    private ArrayList<String> favorites = new ArrayList<>();
    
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
    private Label forecastTime1;

    @FXML
    private Label forecastTime2;

    @FXML
    private Label forecastTime3;

    @FXML
    private Label forecastTime4;

    @FXML
    private Label forecastTime5;
    
    @FXML
    private Label minTemp1;

    @FXML
    private Label minTemp2;

    @FXML
    private Label minTemp3;

    @FXML
    private Label minTemp4;

    @FXML
    private Label minTemp5;
    
    @FXML
    private Label maxTemp1;

    @FXML
    private Label maxTemp2;

    @FXML
    private Label maxTemp3;

    @FXML
    private Label maxTemp4;

    @FXML
    private Label maxTemp5;
    
    @FXML
    private ImageView mainWeatherWind;

    @FXML
    private Label mainWindLabel;

    @FXML
    private MenuButton favouriteList;
    
    @FXML
    
    private void search(ActionEvent event) {
        searchLocation = searchBar.getText().toLowerCase();
        
        if (searchLocation!= null) {
            
            weatherApp.updateInfo(searchLocation);
                
            String name = weatherApp.getCityName();
             if(name == null){
                return;
            }
            currentCity = name;
            String weatherDesc = weatherApp.getWeatherDescription();

            setMainWeatherWind();
            searchBar.clear();
            locationLabel.setText(currentCity);
            temperature = weatherApp.getCurrentTemp();
            temperatureLabel.setText(Integer.toString(temperature) + "°C" );
            currentWeatherLabel.setText("Current Weather:");
            minTempLabel.setText("Min: " + Integer.toString(weatherApp.getMinTemp()) + "°C");
            maxTempLabel.setText("Max: " + Integer.toString(weatherApp.getMaxTemp()) + "°C");
            mainWindLabel.setText(Double.toString(weatherApp.getWindSpeed()) + " m/s");
            weatherLabel.setText(weatherDesc);
            forecastLabel.setText("24h Forecast");
            
            
            setMainWeatherImage(weatherApp.getIconID());         
            updateImages();
        }
    }
     @FXML
    private void searchFavorite(String favLocation) {
        if (!favLocation.equals(currentCity)) {
            
            weatherApp.updateInfo(favLocation);

            currentCity = weatherApp.getCityName();
            
            String weatherDesc = weatherApp.getWeatherDescription();

            setMainWeatherWind();
            searchBar.clear();
            locationLabel.setText(currentCity);
            temperature = weatherApp.getCurrentTemp();
            temperatureLabel.setText(Integer.toString(temperature) + "°C" );
            currentWeatherLabel.setText("Current Weather:");
            minTempLabel.setText("Min: " + Integer.toString(weatherApp.getMinTemp()) + "°C");
            maxTempLabel.setText("Max: " + Integer.toString(weatherApp.getMaxTemp()) + "°C");
            mainWindLabel.setText(Double.toString(weatherApp.getWindSpeed()) + " m/s");
            weatherLabel.setText(weatherDesc);
            forecastLabel.setText("24h Forecast");
            
            
            setMainWeatherImage(weatherApp.getIconID());         
            weatherApp.updateForecast();
            updateImages();
        }
    }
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
  
    @FXML
    private void setMainWeatherImage(String id){
        
        Image image  = new Image (getClass().getResourceAsStream(id + ".png"));
        
        mainWeatherImage.setImage(image);
        mainWeatherImage.setFitWidth(100);
        mainWeatherImage.setFitHeight(100);
    }

    @FXML
    private void setMainWeatherWind(){
        
        Image image  = new Image (getClass().getResourceAsStream("wind.png"));
        
        mainWeatherWind.setImage(image);
        mainWeatherWind.setFitWidth(50);
        mainWeatherWind.setFitHeight(50);
    }

    private void updateImages() {

        JsonArray forecastInfo = weatherApp.getforecastInfo();
        for ( int i = 0; i < 5; i++){
            String icon = forecastInfo.get(i).
                    getAsJsonObject().get("weather").getAsJsonArray().get(0)
                    .getAsJsonObject().get("icon").getAsString();
            String label = forecastInfo.get(i).
                    getAsJsonObject().get("weather").getAsJsonArray().get(0)
                    .getAsJsonObject().get("main").getAsString();
            String time = forecastInfo.get(i).
                    getAsJsonObject().get("dt_txt").getAsString().substring(11,16);
            
            int tempMax = (int) (forecastInfo.get(i).
                    getAsJsonObject().get("main").getAsJsonObject().get("temp_max").getAsDouble()-273.15);
            
            int tempMin = (int) (forecastInfo.get(i).
                    getAsJsonObject().get("main").getAsJsonObject().get("temp_min").getAsDouble()-273.15);
            
            setForecastImage(icon, i);
            setForecastLabel(label,i);
            setForecastTime(time, i);
            setForecastTemp(tempMin,tempMax, i);
        }

    }

    @FXML
    private void setForecastImage(String id, int i) {
        
        Image image  = new Image (getClass().getResourceAsStream(id + ".png"));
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
    
     @FXML
    private void setForecastLabel(String lbl, int i) {
        
        
        switch (i) {
            case 0:
            forecastLabel1.setText(lbl);
            
            break;

            case 1:
            forecastLabel2.setText(lbl);
            break;

            case 2:
            forecastLabel3.setText(lbl);
            break;

            case 3:
            forecastLabel4.setText(lbl);
            break;

            case 4:
            forecastLabel5.setText(lbl);
            break;
        }

    }
     @FXML
    private void setForecastTime(String time, int i) {
        
        //change labels  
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
      @FXML
    private void setForecastTemp(int tempMin, int tempMax,int i) {
        
        //change labels  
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
            System.out.println("An error occurred while saving data to file.");
        }
    }
    public void downloadState(){
        String data = readFromFile();
        if(data == null){
            return;
        }
        String[] memo = data.split(", ");
        searchFavorite(memo[memo.length-1]);
        for(int i = 0; i < memo.length-1;i++){
            String place = memo[i];
             System.out.println(place);
            MenuItem menuItem = new MenuItem(place);
            menuItem.setOnAction(event -> {searchFavorite(place);});
            favouriteList.getItems().add(menuItem);
            favorites.add(memo[i]);
        }
    }
    private String readFromFile(){
        
        String readData;
        try(BufferedReader reader 
                = new BufferedReader(new FileReader("MemoryData.txt"))){
            
            readData = reader.readLine();
            reader.close();
            System.out.println("Data read from file successfully.");
            return readData;
            
        } catch (IOException e) {
            System.out.println("An error occurred while reading from file.");
            return null;
        }
    }
}
