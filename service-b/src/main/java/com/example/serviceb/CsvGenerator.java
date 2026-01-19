package com.example.serviceb;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class CsvGenerator implements CommandLineRunner {
    
    @Override
    public void run(String... args) throws Exception {
        String csvFile = "weather_data.csv";
        java.io.File file = new java.io.File(csvFile);
        
        if (file.exists()) {
            System.out.println("CSV файл уже существует: " + csvFile);
            System.out.println("Размер: " + file.length() + " байт");
            return;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime startDate = LocalDateTime.of(2025, 1, 1, 0, 0);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            // Заголовок CSV
            writer.write("timestamp,city,temperature\n");
            
            // Генерация 10000 записей (2500 часов × 4 города)
            int totalRecords = 0;
            for (int i = 0; i < 2500; i++) {
                for (String city : new String[]{"Moscow", "London", "Paris", "Berlin"}) {
                    // Генерация температуры (используем double)
                    double temp = 15.0 + Math.sin(i) * 10.0;
                    String temperature = String.format("%.2f", temp);
                    
                    String timestamp = startDate.plusHours(i).format(formatter);
                    writer.write(String.format("%s,%s,%s\n", timestamp, city, temperature));
                    totalRecords++;
                }
            }
            
            System.out.println("Создан CSV файл: " + csvFile);
            System.out.println("Записей: " + totalRecords);
            System.out.println("Период: 2025-01-01 до 2025-04-14");
            System.out.println("Города: Moscow, London, Paris, Berlin");
            System.out.println("Тип температур: double (оптимизировано)");
            
        } catch (Exception e) {
            System.err.println("Ошибка при создании CSV: " + e.getMessage());
        }
    }
}