package fi.tuni.prog3.weatherapp;


import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
    private JsonArray forecastInfo;
    
    
    @Override
    public void start(Stage stage) {

        //Creating a new BorderPane.
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10, 10, 10, 10));

        mainWeatherImage = getMainWeatherImage();
        //Adding HBox to the center of the BorderPane.
        root.setCenter(getCenterVBox());

        //Adding button to the BorderPane and aligning it to the right.
        var quitButton = getQuitButton();
        BorderPane.setMargin(quitButton, new Insets(10, 10, 0, 10));
        root.setBottom(quitButton);
        BorderPane.setAlignment(quitButton, Pos.TOP_RIGHT);

        //
        var topGrid = getTopGrid();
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
        System.out.println(weatherObject.get("main"));//tester

        String iconid = weatherObject.get("icon").toString();
        //not implemented right
        setMainWeatherImage(iconid.substring(1,iconid.length()-1));
        
        JsonObject forecastObject = JsonParser.
                parseString(api.getForecast(lat,lon)).getAsJsonObject();
        forecastInfo = forecastObject.get("list").getAsJsonArray();
        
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
        
        leftHBox.getChildren().addAll(new Label("Top Panel"),mainWeatherImage);

        return leftHBox;
    }

    private HBox getBottomHBox() {
        //Creating a VBox for the right side.
        HBox rightHBox = new HBox();
        rightHBox.setPrefHeight(330);
        rightHBox.setStyle("-fx-background-color: #b1c2d4;");

        rightHBox.getChildren().add(new Label("Bottom Panel"));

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
    
    private GridPane getTopGrid(){
        GridPane topGrid = new GridPane();
        return topGrid;
    }
    private ImageView getMainWeatherImage(){
        mainWeatherImage = new ImageView();
        
        return mainWeatherImage;
    }
    private void setMainWeatherImage(String id){
        String stringUrl = "https://openweathermap.org/img/wn/"
                +id+ "@2x.png";
        
        Image image = new Image(stringUrl);
        
        System.out.println(image.getHeight());
        mainWeatherImage.setImage(image);
        mainWeatherImage.setFitWidth(100);
       
    }
}