package com.example.serviceb.model;

import java.time.LocalDateTime;

public class WeatherRecord {
    private LocalDateTime timestamp;
    private String city;
    private double temperature;  // Меняем BigDecimal на double
    
    public WeatherRecord() {}
    
    public WeatherRecord(LocalDateTime timestamp, String city, double temperature) {
        this.timestamp = timestamp;
        this.city = city;
        this.temperature = temperature;
    }
    
    // Геттеры и сеттеры
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public double getTemperature() {
        return temperature;
    }
    
    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }
    
    @Override
    public String toString() {
        return "WeatherRecord{" +
                "timestamp=" + timestamp +
                ", city='" + city + '\'' +
                ", temperature=" + temperature +
                '}';
    }
}