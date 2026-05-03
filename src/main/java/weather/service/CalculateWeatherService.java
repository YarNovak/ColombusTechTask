package weather.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weather.DTO.WeatherDTO;
import weather.DTO.WeatherType;
import weather.handler.WeatherRequestHandler;

public class CalculateWeatherService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(CalculateWeatherService.class);
    public WeatherDTO createWeatherDTO(String city, double temperature){

        String weatherType = WeatherType.calculateWeatherConditions(temperature).getWeatherconditions();

        LOGGER.debug("SERVICE: creating response body");
        return new WeatherDTO(city, temperature, weatherType);

    }

}
