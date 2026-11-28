
package com.weathersense.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weathersense.client.AirQualityApiClient;
import com.weathersense.client.GeocodingApiClient;
import com.weathersense.dto.AirQualityResponse;
import org.springframework.stereotype.Service;

@Service
public class AirQualityService {

    private final AirQualityApiClient airQualityApiClient;
    private final GeocodingApiClient geocodingApiClient;
    private final ObjectMapper objectMapper;

    public AirQualityService(
            AirQualityApiClient airQualityApiClient,
            GeocodingApiClient geocodingApiClient,
            ObjectMapper objectMapper
    ) {
        this.airQualityApiClient = airQualityApiClient;
        this.geocodingApiClient = geocodingApiClient;
        this.objectMapper = objectMapper;
    }

    public AirQualityResponse getAirQuality(String city) {

        try {
            JsonNode results = objectMapper
                    .readTree(geocodingApiClient.searchCity(city))
                    .path("results");

            if (!results.isArray() || results.isEmpty()) {
                throw new IllegalArgumentException("City not found: " + city);
            }

            JsonNode location = results.get(0);

            double latitude = location.path("lat").asDouble();
            double longitude = location.path("lon").asDouble();

            String actualCity = location.path("name").asText(city);

            String response = airQualityApiClient.getAirQuality(
                    latitude, longitude
            );

            JsonNode current = objectMapper
                    .readTree(response)
                    .path("current");

            JsonNode airQuality = current.path("air_quality");

            if (!airQuality.isObject()
                    || !airQuality.hasNonNull("us-epa-index")) {
                throw new IllegalStateException(
                        "Air quality data missing from WeatherAPI"
                );
            }

            double aqi = airQuality.path("us-epa-index").asDouble();
            double pm25 = airQuality.path("pm2_5").asDouble(0);
            double pm10 = airQuality.path("pm10").asDouble(0);
            double co = airQuality.path("co").asDouble(0);

            String status = getAQIStatus(aqi);
            String description = getAQIDescription(status);

            return new AirQualityResponse(
                    actualCity,
                    aqi,
                    status,
                    description,
                    pm25,
                    pm10,
                    co
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to fetch air quality for " + city, e
            );
        }
    }

    private String getAQIStatus(double aqi) {
        return switch ((int) aqi) {
            case 1 -> "Good";
            case 2 -> "Moderate";
            case 3 -> "Poor";
            case 4 -> "Unhealthy";
            case 5 -> "Very Unhealthy";
            case 6 -> "Hazardous";
            default -> "Unknown";
        };
    }

    private String getAQIDescription(String status) {
        return switch (status) {
            case "Good" -> "Air quality is satisfactory.";
            case "Moderate" -> "Air quality is acceptable for most people.";
            case "Poor" -> "Sensitive individuals should limit outdoor activity.";
            case "Unhealthy" -> "Reduce prolonged outdoor exertion.";
            case "Very Unhealthy" -> "Avoid prolonged outdoor activities.";
            case "Hazardous" -> "Avoid outdoor exertion and follow health guidance.";
            default -> "Air quality data unavailable.";
        };
    }
}
