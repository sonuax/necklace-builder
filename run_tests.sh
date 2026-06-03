#!/bin/bash
# Скрипт для запуску тестів на macOS / Linux

echo "=== Запуск тестів проекту Necklace Builder Studio ==="

# Перевірка наявності Java
if ! command -v java &> /dev/null; then
    echo "ERROR: Java не встановлена або відсутня в PATH!"
    exit 1
fi

# Перевірка наявності Maven
if command -v mvn &> /dev/null; then
    echo "Запуск тестів через встановлений Maven..."
    mvn clean test
else
    # Перевірка наявності Maven Wrapper
    if [ -f "./mvnw" ]; then
        echo "Запуск тестів через Maven Wrapper..."
        chmod +x ./mvnw
        ./mvnw clean test
    else
        echo "ERROR: Maven (mvn) не знайдено! Будь ласка, встановіть Maven або запустіть тести безпосередньо з вашої IDE (IntelliJ IDEA)."
        exit 1
    fi
fi
