
package com.weathersense.client;

import org.springframework.stereotype.Component;

@Component
public class AirQualityApiClient {

    private final WeatherApiClient weatherApiClient;

    public AirQualityApiClient(WeatherApiClient weatherApiClient) {
        this.weatherApiClient = weatherApiClient;
    }

    public String getAirQuality(double latitude, double longitude) {
        return weatherApiClient.getWeather(latitude, longitude);
    }
}
