package com.example.serviceb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ServiceBApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ServiceBApplication.class, args);
        
        System.out.println("\n==========================================");
        System.out.println("  WEATHER SERVICE B (OPTIMIZED) ЗАПУЩЕН  ");
        System.out.println("==========================================");
        System.out.println("Порт: 8081");
        System.out.println("Эндпоинты:");
        System.out.println("  GET /weather/history?date=YYYY-MM-DD&city=City");
        System.out.println("  GET /weather/stats");
        System.out.println("  GET /weather/health");
        System.out.println("  GET /weather/performance");
        System.out.println("  GET /actuator/health");
        System.out.println("==========================================\n");
    }
}