#!/bin/bash

# Скрипт запуска оптимизированного сервиса с JFR

echo "=== ЗАПУСК ОПТИМИЗИРОВАННОГО СЕРВИСА С JFR ==="
echo ""

# Сборка проекта
echo "1. Сборка проекта..."
./mvnw clean package -q

echo "2. Запуск сервиса с Java Flight Recorder..."
echo "   Файл профиля: after_opt.jfr"
echo "   Длительность: 120 секунд"
echo ""

# Запуск с JFR
java \
  -XX:+FlightRecorder \
  -XX:StartFlightRecording=name=ServiceBOptimized,filename=after_opt.jfr,duration=120s,dumponexit=true,settings=profile \
  -jar target/service-b-0.0.1-SNAPSHOT.jar