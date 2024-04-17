package fi.tuni.prog3.weatherapp;


import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Queue;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;


/**
 * JavaFX Weather Application.
 */
public class WeatherApp extends Application {

    private String searchLocation;
    private Label locationLabel;
    private ImageView mainWeatherImage;
    private Label weatherLabel;
    private ArrayList<ImageView> forecastImageArray = new ArrayList<>(); //Stores 8 forecast imagesSpots
    private ArrayList<Label> forecastLabelArray = new ArrayList<>();
    private GridPane topBoxGrid;
    private GridPane bottomBoxGrid;
    
    
    @Override
    public void start(Stage stage) {

        //Creating a new BorderPane.
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10, 10, 10, 10));
        for(int i = 0; i <= 8; i++){
            forecastImageArray.add(getImageSpot());
            forecastLabelArray.add(getForecastLabel());
        }
        weatherLabel = getWeatherLabel();
        mainWeatherImage = getImageSpot();
        topBoxGrid = getGrid();
        bottomBoxGrid = getGrid();
        //Adding HBox to the center of the BorderPane.
        root.setCenter(getCenterVBox());

        //Adding button to the BorderPane and aligning it to the right.
        var quitButton = getQuitButton();
        BorderPane.setMargin(quitButton, new Insets(10, 10, 0, 10));
        root.setBottom(quitButton);
        BorderPane.setAlignment(quitButton, Pos.TOP_RIGHT);

        //
        var topGrid = getGrid();
        root.setTop(topGrid);
        
        //Adding location search bar to the top
        var searchBar = getSearchBar();
        topGrid.add(searchBar, 0, 0);
        
         //Adding location Label to the top
        locationLabel = getLocationLabel();
        topGrid.add(locationLabel, 1, 0);
        
        Scene scene = new Scene(root, 500, 600);
        stage.setScene(scene);
        stage.setTitle("WeatherApp");
        stage.show();
    }

    private void updateInfo(String locationName){
        
        //remove when done in private variable
        GetAPI api = new GetAPI();
        
        String[] loc = api.lookUpLocation(locationName).split(":");
        double lat = Double.parseDouble(loc[0]);
        double lon = Double.parseDouble(loc[1]);
        
        JsonObject weatherObject = JsonParser.
                parseString(api.getCurrentWeather(lat,lon)).getAsJsonObject();

        String iconid = weatherObject.get("icon").toString();
        //not implemented right
        setMainWeatherImage(iconid.substring(1,iconid.length()-1));
        
        JsonObject forecastObject = JsonParser.
                parseString(api.getForecast(lat,lon)).getAsJsonObject();
        JsonArray forecastInfo = forecastObject.get("list").getAsJsonArray();
        for ( int i = 0; i < forecastImageArray.size();i++){
            String icon = forecastInfo.get(i).
                    getAsJsonObject().get("weather").getAsJsonArray().get(0)
                    .getAsJsonObject().get("icon").getAsString();
            setForecastImage(icon,i);
        }
        
        
        weatherLabel.setText(weatherObject.get("main").getAsString());
        
    }
    
    public static void main(String[] args) {
        launch();
    }

    private VBox getCenterVBox() {
        //Creating an HBox.
        VBox centerHBox = new VBox(10);
        
        //Adding two VBox to the HBox.
        centerHBox.getChildren().addAll(getTopHBox(), getBottomHBox());

        return centerHBox;
    }

    private HBox getTopHBox() {
        //Creating a VBox for the left side.
        HBox leftHBox = new HBox();
        leftHBox.setPrefHeight(330);
        leftHBox.setStyle("-fx-background-color: #8fc6fd;");
        leftHBox.getChildren().addAll(new Label("Weather Now"), topBoxGrid);
        topBoxGrid.add(mainWeatherImage, 0, 0);
        topBoxGrid.add(weatherLabel, 0, 1);

        return leftHBox;
    }

    private HBox getBottomHBox() {
        //Creating a VBox for the right side.
        HBox rightHBox = new HBox();
        rightHBox.setPrefHeight(330);
        rightHBox.setStyle("-fx-background-color: #b1c2d4;");
        rightHBox.getChildren().addAll(new Label("3-hour Forecast"), bottomBoxGrid);
        int i = 0; //indexing place
        for (ImageView imageSpot : forecastImageArray){
            bottomBoxGrid.add(imageSpot, i, 0);
            bottomBoxGrid.add(forecastLabelArray.get(i), i, 1);
            i++;
        }

        return rightHBox;
    }

    private Button getQuitButton() {
        //Creating a button.
        Button button = new Button("Quit");

        //Adding an event to the button to terminate the application.
        button.setOnAction((ActionEvent event) -> {
            Platform.exit();
        });

        return button;
    }

    private TextField getSearchBar() {
        TextField searchBar = new TextField();
        searchBar.setMaxWidth(200);
        searchBar.setPromptText("Search location");

        searchBar.setOnAction((ActionEvent event) -> {
            searchLocation = searchBar.getText();
            locationLabel.setText(searchLocation.toUpperCase());
            updateInfo(searchLocation);
            searchBar.clear();
            searchBar.setPromptText("Search location");
        });

        return searchBar;
    }
    
    private Label getLocationLabel() {
        Label locationName = new Label("Name of a place you search for");
        locationName.setMaxWidth(200);
        locationName.setFont(new Font("Serif", 18));
        return locationName;
    }
    
    private GridPane getGrid(){
        GridPane Grid = new GridPane();
        return Grid;
    }
    private ImageView getImageSpot(){
        return new ImageView();
    }
    private void setMainWeatherImage(String id){
        String stringUrl = "https://openweathermap.org/img/wn/"
                +id+ "@2x.png";
        
        Image image = new Image(stringUrl);
        
        System.out.println(image.getHeight());
        mainWeatherImage.setImage(image);
        mainWeatherImage.setFitWidth(100);
       
    }
    private void setForecastImage(String id,int i){
        String stringUrl = "https://openweathermap.org/img/wn/"
                +id+ "@2x.png";
        
        Image image = new Image(stringUrl);
        forecastImageArray.get(i).setImage(image);
        forecastImageArray.get(i).setFitWidth(50);
    }
    private Label getWeatherLabel(){
        weatherLabel = new Label("What kind of weather we get?");
        weatherLabel.setMaxWidth(100);
        return weatherLabel;
    }
    private Label getForecastLabel(){
        Label forecastLabel = new Label("label of");
        forecastLabel.setMaxWidth(50);
        return forecastLabel;
    }
}