package com.example.serviceb.utils;

import com.example.serviceb.dto.HistoricalData;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class InefficientDataProcessor {
    
    // Простая версия без сложной логики - для начала
    public List<HistoricalData> parseHistoricalDataFromCsv(String csvContent, String currency) {
        List<HistoricalData> data = new ArrayList<>();
        Pattern pattern = Pattern.compile("(\\d{4}-\\d{2}-\\d{2}),([A-Z]{3}),([\\d.]+),([\\d.]+),([\\d.]+),([\\d.]+),([\\d.]+)");
        
        String[] lines = csvContent.split("\n");
        
        for (String line : lines) {
            Matcher matcher = pattern.matcher(line);
            if (matcher.matches()) {
                try {
                    HistoricalData historicalData = new HistoricalData(
                            LocalDate.parse(matcher.group(1)),
                            matcher.group(2),
                            new BigDecimal(matcher.group(3)),
                            new BigDecimal(matcher.group(4)),
                            new BigDecimal(matcher.group(5)),
                            new BigDecimal(matcher.group(6)),
                            new BigDecimal(matcher.group(7))
                    );
                    
                    if (historicalData.getCurrency().equals(currency)) {
                        data.add(historicalData);
                    }
                } catch (Exception e) {
                    // Просто пропускаем ошибки
                }
            }
        }
        
        return data;
    }
    
    // Упрощенный расчет средней цены
    public BigDecimal calculateAveragePrice(List<HistoricalData> data) {
        if (data == null || data.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal sum = BigDecimal.ZERO;
        for (HistoricalData item : data) {
            sum = sum.add(item.getClose());
        }
        
        return sum.divide(BigDecimal.valueOf(data.size()), 6, RoundingMode.HALF_UP);
    }
    
    // Упрощенный расчет волатильности
    public BigDecimal calculateVolatility(List<HistoricalData> data) {
        if (data.size() < 2) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal mean = calculateAveragePrice(data);
        BigDecimal variance = BigDecimal.ZERO;
        
        for (HistoricalData item : data) {
            BigDecimal diff = item.getClose().subtract(mean);
            variance = variance.add(diff.multiply(diff));
        }
        
        variance = variance.divide(BigDecimal.valueOf(data.size()), 10, RoundingMode.HALF_UP);
        
        // Квадратный корень через Math.sqrt
        return new BigDecimal(Math.sqrt(variance.doubleValue()));
    }
    
    // Упрощенный прогноз
    public BigDecimal predictFutureRate(List<HistoricalData> data, int daysForward) {
        if (data.size() < 2) {
            return data.isEmpty() ? BigDecimal.ZERO : data.get(0).getClose();
        }
        
        // Простой линейный тренд
        BigDecimal firstPrice = data.get(0).getClose();
        BigDecimal lastPrice = data.get(data.size() - 1).getClose();
        BigDecimal changePerDay = lastPrice.subtract(firstPrice)
                .divide(BigDecimal.valueOf(data.size()), 10, RoundingMode.HALF_UP);
        
        return lastPrice.add(changePerDay.multiply(BigDecimal.valueOf(daysForward)));
    }
    
    // Упрощенный расчет корреляций
    public Map<String, BigDecimal> calculateCorrelations(List<HistoricalData> data1, 
                                                        List<HistoricalData> data2) {
        Map<String, BigDecimal> correlations = new HashMap<>();
        
        if (data1.isEmpty() || data2.isEmpty()) {
            correlations.put("pearson", BigDecimal.ZERO);
            return correlations;
        }
        
        // Простая фиктивная корреляция для примера
        BigDecimal correlation = new BigDecimal(0.85); // Фиктивное значение
        
        correlations.put("pearson", correlation.setScale(4, RoundingMode.HALF_UP));
        correlations.put("weighted", correlation.multiply(new BigDecimal("0.9")).setScale(4, RoundingMode.HALF_UP));
        
        return correlations;
    }
}
