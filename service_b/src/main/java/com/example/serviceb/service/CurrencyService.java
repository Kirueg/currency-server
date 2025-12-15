package com.example.serviceb.service;

import com.example.serviceb.dto.CurrencyResponse;
import com.example.serviceb.dto.HistoricalData;
import com.example.serviceb.utils.InefficientDataProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class CurrencyService {
    
    private final InefficientDataProcessor dataProcessor = new InefficientDataProcessor();
    
    public Mono<CurrencyResponse> calculateCurrencyRate(String baseCurrency, String targetCurrency) {
        return Mono.fromCallable(() -> {
            long startTime = System.currentTimeMillis();
            log.info("Начинаем расчет курса от {} к {}", baseCurrency, targetCurrency);
            
            try {
                // Читаем файл
                String csvContent = readHistoricalDataFile();
                
                // Парсим данные
                List<HistoricalData> baseData = dataProcessor.parseHistoricalDataFromCsv(csvContent, baseCurrency);
                List<HistoricalData> targetData = dataProcessor.parseHistoricalDataFromCsv(csvContent, targetCurrency);
                
                if (baseData.isEmpty() || targetData.isEmpty()) {
                    throw new RuntimeException("Данные по валюте не найдены");
                }
                
                // Выполняем расчеты
                BigDecimal currentRate = calculateCurrentRate(baseData, targetData);
                BigDecimal predictedRate = dataProcessor.predictFutureRate(baseData, 30);
                BigDecimal volatility = dataProcessor.calculateVolatility(baseData);
                Map<String, BigDecimal> correlations = dataProcessor.calculateCorrelations(baseData, targetData);
                
                long processingTime = System.currentTimeMillis() - startTime;
                
                // Создаем ответ
                CurrencyResponse response = new CurrencyResponse();
                response.setBaseCurrency(baseCurrency);
                response.setTargetCurrency(targetCurrency);
                response.setCurrentRate(currentRate);
                response.setPredictedRate(predictedRate);
                response.setVolatility(volatility);
                response.setCorrelations(correlations);
                response.setCalculatedAt(LocalDateTime.now());
                response.setProcessingTimeMs(processingTime);
                
                log.info("Расчет курса завершен за {} мс", processingTime);
                return response;
                
            } catch (Exception e) {
                log.error("Ошибка расчета курса", e);
                throw new RuntimeException("Не удалось рассчитать курс", e);
            }
        });
    }
    
    private String readHistoricalDataFile() throws IOException {
        ClassPathResource resource = new ClassPathResource("historical_currency_data.csv");
        return Files.readString(Paths.get(resource.getURI()));
    }
    
    private BigDecimal calculateCurrentRate(List<HistoricalData> baseData, 
                                          List<HistoricalData> targetData) {
        if (baseData.isEmpty() || targetData.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal baseLastPrice = baseData.get(baseData.size() - 1).getClose();
        BigDecimal targetLastPrice = targetData.get(targetData.size() - 1).getClose();
        
        return baseLastPrice.divide(targetLastPrice, 6, BigDecimal.ROUND_HALF_UP);
    }
    
    public Mono<String> getAvailableCurrencies() {
        return Mono.fromCallable(() -> {
            try {
                // Просто возвращаем фиксированный список для простоты
                return "USD,EUR,GBP,JPY,CNY";
            } catch (Exception e) {
                log.error("Ошибка получения списка валют", e);
                return "USD,EUR,GBP,JPY,CNY"; // Запасной вариант
            }
        });
    }
}
