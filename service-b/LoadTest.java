package com.example.serviceb;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.example.serviceb.service.WeatherServiceOptimized;
import reactor.test.StepVerifier;

import java.time.Duration;

@SpringBootTest
public class LoadTest {
    
    @Autowired
    private WeatherServiceOptimized weatherService;
    
    @Test
    public void testPerformance() {
        long startTime = System.currentTimeMillis();
        
        // Тест 10 запросов
        for (int i = 1; i <= 10; i++) {
            String date = String.format("2025-01-%02d", i);
            
            weatherService.getWeatherByDateAndCity(date, "Moscow")
                .count()
                .block(Duration.ofSeconds(1));
            
            System.out.println("Запрос " + i + " выполнен");
        }
        
        long endTime = System.currentTimeMillis();
        System.out.println("Общее время 10 запросов: " + (endTime - startTime) + " мс");
    }
    
    @Test
    public void testStatistics() {
        var stats = weatherService.getStatistics();
        System.out.println("Статистика сервиса:");
        stats.forEach((key, value) -> System.out.println(key + ": " + value));
    }
}