package com.example.serviceb.service;

import com.example.serviceb.model.WeatherRecord;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class WeatherService {
    
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // ОПТИМИЗАЦИЯ 1: Кэширование данных при старте
    // Структура: Date -> City -> List of WeatherRecords (O(1) поиск)
    private final Map<LocalDate, Map<String, List<WeatherRecord>>> dateCityIndex = new HashMap<>();
    
    // ОПТИМИЗАЦИЯ 2: Вычисляем среднее один раз
    private double cachedAverage = 0.0;
    private int totalRecords = 0;
    private long dataLoadTime = 0;
    
    public WeatherService() {
        long startTime = System.currentTimeMillis();
        loadAndIndexData();
        long endTime = System.currentTimeMillis();
        dataLoadTime = endTime - startTime;
        
        System.out.println("=== WEATHER SERVICE OPTIMIZED ===");
        System.out.println("Данные загружены за: " + dataLoadTime + " мс");
        System.out.println("Всего записей: " + totalRecords);
        System.out.println("Индексировано дней: " + dateCityIndex.size());
        System.out.println("Средняя температура: " + cachedAverage);
        System.out.println("==================================");
    }
    
    // Загрузка и индексация данных один раз при старте
    private void loadAndIndexData() {
        List<WeatherRecord> allRecords = new ArrayList<>();
        
        try {
            // Чтение CSV файла из ресурсов
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(new ClassPathResource("weather_data.csv").getInputStream()));
            
            String line;
            boolean firstLine = true;
            double temperatureSum = 0.0;
            
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false; // Пропускаем заголовок
                    continue;
                }
                
                String[] parts = line.split(",");
                if (parts.length != 3) continue;
                
                // Парсинг данных
                LocalDateTime timestamp = LocalDateTime.parse(parts[0], formatter);
                String city = parts[1];
                double temperature = Double.parseDouble(parts[2]); // ОПТИМИЗАЦИЯ: double вместо BigDecimal
                
                // Создание объекта записи
                WeatherRecord record = new WeatherRecord(timestamp, city, temperature);
                allRecords.add(record);
                
                // Суммирование для среднего
                temperatureSum += temperature;
            }
            reader.close();
            
            // Построение индекса для быстрого поиска
            buildIndex(allRecords);
            
            // Вычисление среднего значения
            if (!allRecords.isEmpty()) {
                cachedAverage = temperatureSum / allRecords.size();
            }
            
            totalRecords = allRecords.size();
            
        } catch (Exception e) {
            System.err.println("Ошибка при загрузке данных: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Построение индекса для O(1) поиска
    private void buildIndex(List<WeatherRecord> records) {
        for (WeatherRecord record : records) {
            LocalDate date = record.getTimestamp().toLocalDate();
            String city = record.getCity();
            
            // Используем computeIfAbsent для создания вложенной структуры
            dateCityIndex
                .computeIfAbsent(date, k -> new HashMap<>())
                .computeIfAbsent(city, k -> new ArrayList<>())
                .add(record);
        }
        
        // Сортировка записей по времени внутри каждого списка
        for (Map<String, List<WeatherRecord>> cityMap : dateCityIndex.values()) {
            for (List<WeatherRecord> cityRecords : cityMap.values()) {
                cityRecords.sort(Comparator.comparing(WeatherRecord::getTimestamp));
            }
        }
    }
    
    // ОПТИМИЗИРОВАННЫЙ метод поиска (O(1) вместо O(n))
    public Flux<WeatherRecord> getWeatherByDateAndCity(String date, String city) {
        long startTime = System.nanoTime();
        
        try {
            LocalDate localDate = LocalDate.parse(date);
            List<WeatherRecord> result = Collections.emptyList();
            
            // Быстрый поиск через индекс
            Map<String, List<WeatherRecord>> cityMap = dateCityIndex.get(localDate);
            if (cityMap != null) {
                result = cityMap.get(city);
                if (result == null) {
                    result = Collections.emptyList();
                }
            }
            
            long endTime = System.nanoTime();
            long processingTime = (endTime - startTime) / 1_000_000; // мс
            
            // Логирование для демонстрации производительности
            if (processingTime > 1) {
                System.out.println("Запрос " + date + "/" + city + ": " + processingTime + " мс, записей: " + result.size());
            }
            
            return Flux.fromIterable(result);
            
        } catch (Exception e) {
            System.err.println("Ошибка при обработке запроса: " + e.getMessage());
            return Flux.error(e);
        }
    }
    
    // Дополнительные методы для мониторинга
    
    public double getCachedAverage() {
        return cachedAverage;
    }
    
    public int getTotalRecords() {
        return totalRecords;
    }
    
    public int getIndexedDays() {
        return dateCityIndex.size();
    }
    
    public long getDataLoadTime() {
        return dataLoadTime;
    }
    
    // Статистика сервиса
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRecords", totalRecords);
        stats.put("indexedDays", dateCityIndex.size());
        stats.put("cachedAverage", cachedAverage);
        stats.put("dataLoadTimeMs", dataLoadTime);
        stats.put("status", "OPTIMIZED");
        
        // Подсчет уникальных городов
        Set<String> cities = new HashSet<>();
        for (Map<String, List<WeatherRecord>> cityMap : dateCityIndex.values()) {
            cities.addAll(cityMap.keySet());
        }
        stats.put("uniqueCities", cities.size());
        
        return stats;
    }
}