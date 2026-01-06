package com.tiyophlos.weather.weatherapi.service;

import com.tiyophlos.weather.weatherapi.dto.GeocodingResponse;
import com.tiyophlos.weather.weatherapi.dto.OpenMeteoWeatherResponse;
import com.tiyophlos.weather.weatherapi.dto.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WeatherService {

    private final RestTemplate restTemplate;
    private final String geocodeUrl;
    private final String forecastUrl;

    public WeatherService(
            RestTemplate restTemplate,
            @Value("${weather.api.geocode-url}") String geocodeUrl,
            @Value("${weather.api.forecast-url}") String forecastUrl
    ) {
        this.restTemplate = restTemplate;
        this.geocodeUrl = geocodeUrl;
        this.forecastUrl = forecastUrl;
    }

    @Cacheable(value = "weather", key = "#city")
    public WeatherResponse getWeather(String city) {

        /* 1️⃣ City → latitude & longitude */
        String geocodeRequest =
                geocodeUrl + "?name=" + city + "&count=1";

        GeocodingResponse geoResponse =
                restTemplate.getForObject(geocodeRequest, GeocodingResponse.class);

        if (geoResponse == null
                || geoResponse.getResults() == null
                || geoResponse.getResults().isEmpty()) {
            throw new RuntimeException("City not found");
        }

        GeocodingResponse.Result location =
                geoResponse.getResults().get(0);

        /* 2️⃣ Coordinates → weather */
        String weatherRequest =
                forecastUrl
                        + "?latitude=" + location.getLatitude()
                        + "&longitude=" + location.getLongitude()
                        + "&current_weather=true";

        OpenMeteoWeatherResponse weatherResponse =
                restTemplate.getForObject(weatherRequest, OpenMeteoWeatherResponse.class);

        if (weatherResponse == null || weatherResponse.getCurrent_weather() == null) {
            throw new RuntimeException("Weather data unavailable");
        }

        /* 3️⃣ External → internal mapping */
        return new WeatherResponse(
                location.getName(),
                mapWeatherCode(
                        weatherResponse.getCurrent_weather().getWeathercode()
                ),
                weatherResponse.getCurrent_weather().getTemperature()
        );
    }

    /* Open-Meteo weather code → readable condition */
    private String mapWeatherCode(int code) {
        return switch (code) {
            case 0 -> "Clear";
            case 1, 2, 3 -> "Cloudy";
            case 45, 48 -> "Fog";
            case 51, 53, 55 -> "Drizzle";
            case 61, 63, 65 -> "Rain";
            case 71, 73, 75 -> "Snow";
            default -> "Unknown";
        };
    }
}

