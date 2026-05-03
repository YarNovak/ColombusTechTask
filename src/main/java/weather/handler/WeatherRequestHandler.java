package weather.handler;

import weather.DTO.WeatherDTO;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import weather.exceptions.CityNotFoundException;
import weather.operator.OpenMeteOperator;
import weather.operator.WeatherOperator;
import weather.service.CalculateWeatherService;

import java.util.Map;
import java.util.Optional;

public class WeatherRequestHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final WeatherOperator weatherOperator;
    private final CalculateWeatherService weatherService;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final Map<String, String> HEADERS = Map.of(

            "Content-Type", "application/json",
            "Access-Control-Allow-Origin", "*"

    );

    public WeatherRequestHandler() {
        this(new OpenMeteOperator(), new CalculateWeatherService());
    }
    public WeatherRequestHandler(WeatherOperator weatherOperator, CalculateWeatherService weatherService) {
        this.weatherOperator = weatherOperator;
        this.weatherService = weatherService;
    }


    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent apiGatewayProxyRequestEvent, Context context) {
        LambdaLogger logger = context.getLogger();
        long startTime = System.currentTimeMillis();

        try{

            String city = Optional.ofNullable(apiGatewayProxyRequestEvent.getQueryStringParameters())
                    .map(parameter -> parameter.get("city"))
                    .filter(location -> !location.isBlank())
                    .orElse("Wroclaw").trim();

            logger.log("HANDLER: Received city: " + city);

            double temperature = weatherOperator.calculateTemperature(city);
            logger.log("HANDLER: found temperature equals: " + temperature);

            WeatherDTO weatherDTO = weatherService.createWeatherDTO(city, temperature);
            long requestTime = System.currentTimeMillis() - startTime;
            logger.log("SUCCESS: Request processed in "+requestTime  + "ms.");

            return makeResponse(200, weatherDTO);
        }
        catch (CityNotFoundException e) {
            logger.log("CLIENT ERROR: " + e.getMessage());
            return makeResponse(404, Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.log("CRITICAL ERROR: " + e.getMessage());
            e.printStackTrace();
            return makeResponse(500, Map.of("error", "Internal Server Error"));
        }
    }

    public APIGatewayProxyResponseEvent makeResponse(int statusCode, Object responseBody) {

        try{
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(statusCode)
                    .withHeaders(HEADERS)
                    .withBody(OBJECT_MAPPER.writeValueAsString(responseBody));
        }
        catch (JsonProcessingException e){
            return new APIGatewayProxyResponseEvent().withStatusCode(500);
        }

    }
}
