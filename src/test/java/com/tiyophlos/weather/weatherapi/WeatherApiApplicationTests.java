package com.tiyophlos.weather.weatherapi;

import com.tiyophlos.weather.weatherapi.dto.GeocodingResponse;
import com.tiyophlos.weather.weatherapi.dto.OpenMeteoWeatherResponse;
import com.tiyophlos.weather.weatherapi.dto.WeatherResponse;
import com.tiyophlos.weather.weatherapi.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeatherApiApplicationTests {

    @Mock
    private RestTemplate restTemplate;

    @Test
    void getWeatherReturnsMappedResponse() {
        WeatherService service = new WeatherService(
                restTemplate,
                "https://geo.example.com",
                "https://weather.example.com"
        );

        GeocodingResponse geoResponse = geocodingResponse("Paris", 48.8566, 2.3522);
        OpenMeteoWeatherResponse weatherResponse = openMeteoResponse(12.5, 63);

        when(restTemplate.getForObject(
                "https://geo.example.com?name=Paris&count=1",
                GeocodingResponse.class
        )).thenReturn(geoResponse);

        when(restTemplate.getForObject(
                "https://weather.example.com?latitude=48.8566&longitude=2.3522&current_weather=true",
                OpenMeteoWeatherResponse.class
        )).thenReturn(weatherResponse);

        WeatherResponse response = service.getWeather("Paris");

        assertEquals("Paris", response.getCity());
        assertEquals("Rain", response.getCondition());
        assertEquals(12.5, response.getTemperature());
    }

    @Test
    void getWeatherThrowsWhenCityNotFound() {
        WeatherService service = new WeatherService(
                restTemplate,
                "https://geo.example.com",
                "https://weather.example.com"
        );

        GeocodingResponse geoResponse = new GeocodingResponse();

        when(restTemplate.getForObject(
                "https://geo.example.com?name=Nowhere&count=1",
                GeocodingResponse.class
        )).thenReturn(geoResponse);

        RuntimeException error = assertThrows(RuntimeException.class, () -> service.getWeather("Nowhere"));
        assertEquals("City not found", error.getMessage());
    }

    @Test
    void getWeatherThrowsWhenWeatherMissing() {
        WeatherService service = new WeatherService(
                restTemplate,
                "https://geo.example.com",
                "https://weather.example.com"
        );

        GeocodingResponse geoResponse = geocodingResponse("Paris", 48.8566, 2.3522);
        OpenMeteoWeatherResponse weatherResponse = new OpenMeteoWeatherResponse();

        when(restTemplate.getForObject(
                "https://geo.example.com?name=Paris&count=1",
                GeocodingResponse.class
        )).thenReturn(geoResponse);

        when(restTemplate.getForObject(
                "https://weather.example.com?latitude=48.8566&longitude=2.3522&current_weather=true",
                OpenMeteoWeatherResponse.class
        )).thenReturn(weatherResponse);

        RuntimeException error = assertThrows(RuntimeException.class, () -> service.getWeather("Paris"));
        assertEquals("Weather data unavailable", error.getMessage());
    }

    private GeocodingResponse geocodingResponse(String name, double latitude, double longitude) {
        GeocodingResponse response = new GeocodingResponse();
        GeocodingResponse.Result result = new GeocodingResponse.Result();

        ReflectionTestUtils.setField(result, "name", name);
        ReflectionTestUtils.setField(result, "latitude", latitude);
        ReflectionTestUtils.setField(result, "longitude", longitude);

        ReflectionTestUtils.setField(response, "results", List.of(result));
        return response;
    }

    private OpenMeteoWeatherResponse openMeteoResponse(double temperature, int weatherCode) {
        OpenMeteoWeatherResponse response = new OpenMeteoWeatherResponse();
        OpenMeteoWeatherResponse.CurrentWeather currentWeather = new OpenMeteoWeatherResponse.CurrentWeather();

        ReflectionTestUtils.setField(currentWeather, "temperature", temperature);
        ReflectionTestUtils.setField(currentWeather, "weathercode", weatherCode);
        ReflectionTestUtils.setField(response, "current_weather", currentWeather);

        return response;
    }
}
