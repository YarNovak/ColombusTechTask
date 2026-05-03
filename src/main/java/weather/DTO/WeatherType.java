package weather.DTO;

public enum WeatherType {

    FREEZING("Freezing"),
    COLD("Cold"),
    MILD("Mild"),
    WARM("Warm"),
    HOT("Hot");

    private final String weatherconditions;

    WeatherType(String weatherconditions) {
        this.weatherconditions= weatherconditions;
    }

    public String getWeatherconditions() {
        return weatherconditions;
    }

    public static WeatherType calculateWeatherConditions(double temperature) {

        if(temperature < 0) return WeatherType.FREEZING;
        if (temperature <= 10) return WeatherType.COLD;
        if (temperature <=20) return WeatherType.MILD;
        if (temperature <=30) return WeatherType.WARM;
        return WeatherType.HOT;

    }

}
