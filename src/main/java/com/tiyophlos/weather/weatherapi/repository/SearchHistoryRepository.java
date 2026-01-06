package com.tiyophlos.weather.weatherapi.repository;

import com.tiyophlos.weather.weatherapi.entity.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findByCity(String city);

    List<SearchHistory> findBySearchTimestampBetween(LocalDateTime start, LocalDateTime end);

    List<SearchHistory> findAllByOrderBySearchTimestampDesc();
}
