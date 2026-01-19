package com.example.serviceb.controller;

import com.example.serviceb.model.WeatherRecord;
import com.example.serviceb.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
public class WeatherController {
    
    @Autowired
    private WeatherService weatherService;
    
    @GetMapping("/weather/history")
    public Flux<WeatherRecord> getWeatherHistory(
            @RequestParam String date,
            @RequestParam String city) {
        return weatherService.getWeatherByDateAndCity(date, city);
    }
    
    @GetMapping("/weather/stats")
    public Map<String, Object> getStatistics() {
        return weatherService.getStatistics();
    }
    
    @GetMapping("/weather/health")
    public Map<String, String> healthCheck() {
        return Map.of(
            "status", "UP",
            "service", "Weather Service B (Optimized)",
            "version", "3.0",
            "optimized", "true",
            "records", String.valueOf(weatherService.getTotalRecords()),
            "avgTemp", String.format("%.2f", weatherService.getCachedAverage())
        );
    }
    
    @GetMapping("/weather/performance")
    public Map<String, Object> performance() {
        return Map.of(
            "dataLoadTimeMs", weatherService.getDataLoadTime(),
            "totalRecords", weatherService.getTotalRecords(),
            "indexedDays", weatherService.getIndexedDays(),
            "searchComplexity", "O(1)",
            "memoryUsage", "cached",
            "optimizations", "caching, indexing, primitive types"
        );
    }
}