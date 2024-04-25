package fi.tuni.prog3.weatherapp;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class GetAPI implements iAPI {

    private int tempCelsius;

    public int getTemperature() {
        return tempCelsius;
    }

    @Override
    public String lookUpLocation(String loc) {
      
        String urlString = "http://api.openweathermap.org/geo/1.0/direct?q="
                +loc+"&appid=1b79686a9c6afae4b46d3cba8e736d42";
        try{
            HttpURLConnection conn = GetApiResponse(urlString);
            //lvl 200 Ok ,lvl400 bad request, forbidden etc,
            //lvl 500 service/network problem
            if(conn.getResponseCode() == 500){
                return "Network/Service failure";
            }
            if(conn.getResponseCode() == 400){
                return "Bad request. This should not happen";
            }
            StringBuilder resultJson = new StringBuilder();
            Scanner scn = new Scanner(conn.getInputStream());
            while(scn.hasNext()){
                resultJson.append(scn.nextLine());
            }
            scn.close();
            conn.disconnect();
            JsonArray jsonArray = JsonParser.parseString(resultJson.toString())
                    .getAsJsonArray();

            if (jsonArray.size() == 0) {
                return null;
            }
            System.out.println(jsonArray);
            JsonObject jsonObject = jsonArray.get(0).getAsJsonObject();

            JsonElement city = jsonObject.get("name");
            JsonElement lat = jsonObject.get("lat");
            JsonElement lon = jsonObject.get("lon");
            
            System.out.println(lat); 
            System.out.println(lon);
            
            return city + ":" + lat + ":" + lon;
        }catch(IOException e){
            e.getStackTrace();
            return null;
        }
    }


    @Override
    public String getCurrentWeather(double lat, double lon) {
        String urlString = "https://api.openweathermap.org/data/2.5/weather?"
                + "lat=" +lat+ "&lon=" + lon 
                + "&appid=1b79686a9c6afae4b46d3cba8e736d42";
        try{
            HttpURLConnection conn = GetApiResponse(urlString);
            //lvl 200 Ok ,lvl400 bad request, forbidden etc,
            //lvl 500 service/network problem
            if(conn.getResponseCode() == 500){
                return "Network/Service failure";
            }
            if(conn.getResponseCode() == 400){
                return "Bad request. This should not happen";
            }
            StringBuilder resultJson = new StringBuilder();
            Scanner scn = new Scanner(conn.getInputStream());
            while(scn.hasNext()){
                resultJson.append(scn.nextLine());
            }
            scn.close();
            conn.disconnect();
            JsonObject jsonObject = JsonParser.parseString(resultJson.toString())
                    .getAsJsonObject();

            System.out.println(jsonObject);

            JsonObject weather = (JsonObject) jsonObject.get("weather").getAsJsonArray().get(0);
            JsonObject main = jsonObject.get("main").getAsJsonObject();
            double temp = main.get("temp").getAsDouble();

            // Convert tmeperature to celsius and store it to private variable
            temp = temp - 273.15;

            tempCelsius = (int) temp;

            System.out.println(weather);
            System.out.println(tempCelsius);

            return weather.toString();

        }catch(IOException e){   
            throw new UnsupportedOperationException("Unimplemented method 'lookUpLocation'");
        }
    }

    @Override
    public String getForecast(double lat, double lon) {
        //Gets the 3 hour forecast
        
       String urlString = "https://api.openweathermap.org/data/2.5/forecast?lat="
               + lat + "&lon=" + lon
               +"&appid=1b79686a9c6afae4b46d3cba8e736d42";
        try{
            HttpURLConnection conn = GetApiResponse(urlString);
            //lvl 200 Ok ,lvl400 bad request, forbidden etc,
            //lvl 500 service/network problem
            if(conn.getResponseCode() == 500){
                return "Network/Service failure";
            }
            if(conn.getResponseCode() == 400){
                return "Bad request. This should not happen";
            }
            StringBuilder resultJson = new StringBuilder();
            Scanner scn = new Scanner(conn.getInputStream());
            while(scn.hasNext()){
                resultJson.append(scn.nextLine());
            }
            scn.close();
            conn.disconnect();
            return resultJson.toString();
            
        }catch(IOException e){   
            throw new UnsupportedOperationException("It is but badly implemented");
        }
    }
    private static HttpURLConnection GetApiResponse(String urlString){
        try{
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.connect();
            return conn;        
        }catch(IOException e){
            e.printStackTrace();
            return null;
        }
    }
}