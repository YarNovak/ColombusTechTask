package weather.operator;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weather.exceptions.CityNotFoundException;
import weather.exceptions.OperatorException;
import weather.handler.WeatherRequestHandler;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import java.time.Duration;

public class OpenMeteOperator implements WeatherOperator {


    private static final Logger LOGGER =
            LoggerFactory.getLogger(OpenMeteOperator.class);
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final String CITY_URL = "https://geocoding-api.open-meteo.com/v1/search?name=%s&count=1";
    private static final String WEATHER_URL = "https://api.open-meteo.com/v1/forecast?latitude=%f&longitude=%f&current=temperature_2m";

    @Override
    public double calculateTemperature(String location) throws Exception {

        LOGGER.debug("METEOPERATOR: getting information for: " + location);
        JsonNode city = getCityInfo(location);

        double latitude = city.get("latitude").asDouble();
        double longitude = city.get("longitude").asDouble();

        LOGGER.debug("METEOPERATOR: received coordinates for: " + location + ", lat = " + latitude + "; lon = " + longitude);

        return getTemperature(latitude, longitude);

    }

    private JsonNode getCityInfo(String location) throws Exception {
        String city_url = String.format(CITY_URL, URLEncoder.encode(location, StandardCharsets.UTF_8));
        JsonNode cityJSON = requestcall(city_url);

        if(!(cityJSON.has("results")) || cityJSON.get("results").isEmpty()) {
            LOGGER.warn("City was not found: " + location);
            throw new CityNotFoundException("City not found: " + location);
        }

        return cityJSON.get("results").get(0);

    }

    private double getTemperature(double latitude, double longitude) throws Exception {

        String url = String.format(WEATHER_URL, latitude, longitude);
        JsonNode weatherJSON = requestcall(url);

        if (!weatherJSON.has("current")) {
            throw new OperatorException("Weather data format error");
        }

        return weatherJSON.get("current").get("temperature_2m").asDouble();

    }

    private JsonNode requestcall(String url) throws Exception {

        LOGGER.debug("METEOPERATOR: calling request for:" + url);


        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        if(response.statusCode() == 200) {
            LOGGER.info("METEOPERATOR: status code 200 for calling:" + url);
            return OBJECT_MAPPER.readTree(response.body());
        }
        else{
            LOGGER.error("METEOPERATOR: " + url +" failed with status code " + response.statusCode());
            throw new OperatorException("API error: " + response.statusCode());
        }

    }
}
