package com.tiyophlos.weather.weatherapi.service;

import com.tiyophlos.weather.weatherapi.entity.SearchHistory;
import com.tiyophlos.weather.weatherapi.repository.SearchHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SearchHistoryService {

    private final SearchHistoryRepository searchHistoryRepository;

    public SearchHistoryService(SearchHistoryRepository searchHistoryRepository) {
        this.searchHistoryRepository = searchHistoryRepository;
    }

    public void logSearch(String city, boolean success, String errorMessage) {
        SearchHistory searchHistory = new SearchHistory(
                city,
                LocalDateTime.now(),
                success,
                errorMessage
        );
        searchHistoryRepository.save(searchHistory);
    }

    public List<SearchHistory> getAllSearchHistory() {
        return searchHistoryRepository.findAllByOrderBySearchTimestampDesc();
    }

    public List<SearchHistory> getSearchHistoryByCity(String city) {
        return searchHistoryRepository.findByCity(city);
    }

    public List<SearchHistory> getSearchHistoryBetween(LocalDateTime start, LocalDateTime end) {
        return searchHistoryRepository.findBySearchTimestampBetween(start, end);
    }
}
