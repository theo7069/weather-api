package com.tiyophlos.weather.weatherapi.controller;

import com.tiyophlos.weather.weatherapi.dto.WeatherResponse;
import com.tiyophlos.weather.weatherapi.entity.SearchHistory;
import com.tiyophlos.weather.weatherapi.service.SearchHistoryService;
import com.tiyophlos.weather.weatherapi.service.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/weather")
public class WeatherController {

    private final WeatherService weatherService;
    private final SearchHistoryService searchHistoryService;

    public WeatherController(WeatherService weatherService, SearchHistoryService searchHistoryService) {
        this.weatherService = weatherService;
        this.searchHistoryService = searchHistoryService;
    }

    @GetMapping
    public WeatherResponse getWeather(@RequestParam String city) {
        try {
            WeatherResponse response = weatherService.getWeather(city);
            searchHistoryService.logSearch(city, true, null);
            return response;
        } catch (Exception e) {
            searchHistoryService.logSearch(city, false, e.getMessage());
            throw e;
        }
    }

    @GetMapping("/history")
    public List<SearchHistory> getSearchHistory() {
        return searchHistoryService.getAllSearchHistory();
    }

    @GetMapping("/history/city")
    public List<SearchHistory> getSearchHistoryByCity(@RequestParam String city) {
        return searchHistoryService.getSearchHistoryByCity(city);
    }
}

