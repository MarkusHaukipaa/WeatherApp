package fi.tuni.prog3.weatherapp;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Class for interacting with the OpenWeatherMap API.
 * Provides methods to fetch current weather data, forecast, and location
 * coordinates.
 */
public class GetAPI implements iAPI {

    private int tempCelsius;
    private int minTempCelsius;
    private int maxTempCelsius;
    private double mainWindSpeed;

    /**
     * Gets the current temperature in Celsius.
     * @return int
     */
    public int getCurrentTemp() {
        return tempCelsius;
    }

    /**
     * Gets the minimum temperature in Celsius.
     * @return int
     */
    public int getMinTemp() {
        return minTempCelsius;
    }

    /**
     * Gets the maximum temperature in Celsius.
     * @return int
     */
    public int getMaxTemp() {
        return maxTempCelsius;
    }

    /**
     * Gets the current wind speed.
     * @return The wind speed in meters per second.
     */
    public double getWindSpeed() {
        return mainWindSpeed;
    }

    /**
     * Returns coordinates for a location.
     * @param loc Name of the location for which coordinates should be fetched.
     * @return String.
     */
    @Override
    public String lookUpLocation(String loc) {

        // Encode location string to handle possible dieresis
        try {
            loc = URLEncoder.encode(loc, StandardCharsets.UTF_8.toString());

        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        String urlString = "http://api.openweathermap.org/geo/1.0/direct?q="
                + loc + "&appid=1b79686a9c6afae4b46d3cba8e736d42";
        try {
            HttpURLConnection conn = GetApiResponse(urlString);
            if (handleResponse(conn) == true) {
                return null;
            }

            StringBuilder resultJson = new StringBuilder();
            Scanner scn = new Scanner(conn.getInputStream(), "UTF-8");
            while (scn.hasNext()) {
                resultJson.append(scn.nextLine());
            }
            scn.close();
            conn.disconnect();
            JsonArray jsonArray = JsonParser.parseString(resultJson.toString())
                    .getAsJsonArray();

            if (jsonArray.size() == 0) {
                return null;

            }
            JsonObject jsonObject = jsonArray.get(0).getAsJsonObject();

            JsonElement city = jsonObject.get("name");
            JsonElement lat = jsonObject.get("lat");
            JsonElement lon = jsonObject.get("lon");

            System.out.println(lat);
            System.out.println(lon);

            return city + ":" + lat + ":" + lon;

        } catch (IOException e) {
            e.getStackTrace();
            return null;
        }
    }

    /**
     * Returns the current weather for the given coordinates.
     * @param lat The latitude of the location.
     * @param lon The longitude of the location.
     * @return String.
     */
    @Override
    public String getCurrentWeather(double lat, double lon) {

        String urlString = "https://api.openweathermap.org/data/2.5/weather?"
                + "lat=" + lat + "&lon=" + lon
                + "&appid=1b79686a9c6afae4b46d3cba8e736d42";
        try {
            HttpURLConnection conn = GetApiResponse(urlString);
            if (handleResponse(conn) == true) {
                return null;
            }

            StringBuilder resultJson = new StringBuilder();
            Scanner scn = new Scanner(conn.getInputStream(), "UTF-8");
            while (scn.hasNext()) {
                resultJson.append(scn.nextLine());
            }

            scn.close();
            conn.disconnect();
            JsonObject jsonObject = JsonParser.parseString(resultJson.toString())
                    .getAsJsonObject();

     
            // Parse weather data from the JsonObject
            JsonObject weather = (JsonObject) jsonObject.get("weather").getAsJsonArray().get(0);
            JsonObject main = jsonObject.get("main").getAsJsonObject();
            double temp = main.get("temp").getAsDouble();
            double minTemp = main.get("temp_min").getAsDouble();
            double maxTemp = main.get("temp_max").getAsDouble();

            double WindSpeed = jsonObject.get("wind").getAsJsonObject().get("speed").getAsDouble();

            // Convert temperatures to celsius and store them to private variables.
            temp = temp - 273.15;
            minTemp = minTemp - 273.15;
            maxTemp = maxTemp - 273.15;

            tempCelsius = (int) temp;
            minTempCelsius = (int) minTemp;
            maxTempCelsius = (int) maxTemp;
            mainWindSpeed = WindSpeed;

            System.out.println(weather);
            return weather.toString();

        } catch (IOException e) {
            throw new UnsupportedOperationException("Unimplemented method 'lookUpLocation'");
        }
    }

    /**
     * Returns a forecast for the given coordinates.
     * @param lat The latitude of the location.
     * @param lon The longitude of the location.
     * @return String.
     */
    @Override
    public String getForecast(double lat, double lon) {
        String urlString = "https://api.openweathermap.org/data/2.5/forecast?lat="
                + lat + "&lon=" + lon
                + "&appid=1b79686a9c6afae4b46d3cba8e736d42";

        try {
            HttpURLConnection conn = GetApiResponse(urlString);

            if (handleResponse(conn) == true) {
                return null;
            }

            StringBuilder resultJson = new StringBuilder();
            Scanner scn = new Scanner(conn.getInputStream(), "UTF-8");
            while (scn.hasNext()) {
                resultJson.append(scn.nextLine());
            }
            scn.close();
            conn.disconnect();
            return resultJson.toString();

        } catch (IOException e) {
            throw new UnsupportedOperationException();
        }
    }
    /**
     * Handles the HTTP response from the API request.
     * Checks the response code and prints appropriate messages for different status codes.
     * lvl 200 response code is OK, lvl 400 is bad request/forbidden, and lvl 500 indicates network/service problems
     * @param connection The HttpURLConnection object representing the connection.
     * @return true if the response code is 500 or 400, true otherwise.
     */
    private static boolean handleResponse(HttpURLConnection connection) {
        try {
            int responseCode = connection.getResponseCode();
            
            if (responseCode == 500) {
                System.out.println("Network/Service failure");
                return true;

            } else if (responseCode == 400) {
                System.out.println("Bad request. This should not happen");
                return true;
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }
    /**
     * Sends a GET request to the specified URL and returns the HttpURLConnection object.
     * @param urlString The URL to which the GET request is sent.
     * @return The HttpURLConnection object representing the connection, or null if an IOException occurs.
     */
    private static HttpURLConnection GetApiResponse(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.connect();
            return conn;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

}