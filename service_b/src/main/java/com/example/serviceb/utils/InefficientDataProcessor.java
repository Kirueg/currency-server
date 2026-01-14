package com.example.serviceb.utils;

import com.example.serviceb.dto.HistoricalData;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class InefficientDataProcessor {
    
    public List<HistoricalData> parseHistoricalDataFromCsv(String csvContent, String currency) {
        List<HistoricalData> data = new ArrayList<>();
        
        String regex = "(\\d{4}-\\d{2}-\\d{2}),([A-Z]{3}),(\\d+\\.\\d+),(\\d+\\.\\d+),(\\d+\\.\\d+),(\\d+\\.\\d+),(\\d+\\.\\d+)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(csvContent);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        while (matcher.find()) {
            String foundCurrency = matcher.group(2);
            if (foundCurrency.equals(currency)) {
                HistoricalData historicalData = new HistoricalData();
                historicalData.setDate(LocalDate.parse(matcher.group(1), formatter));
                historicalData.setCurrency(foundCurrency);
                historicalData.setOpen(new BigDecimal(matcher.group(3)));
                historicalData.setHigh(new BigDecimal(matcher.group(4)));
                historicalData.setLow(new BigDecimal(matcher.group(5)));
                historicalData.setClose(new BigDecimal(matcher.group(6)));
                historicalData.setVolume(new BigDecimal(matcher.group(7)));
                data.add(historicalData);
            }
        }
        
        log.info("Parsed {} records for currency {}", data.size(), currency);
        return data;
    }
    
    public BigDecimal calculateVolatility(List<HistoricalData> data) {
        if (data.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        List<BigDecimal> prices = new ArrayList<>();
        for (HistoricalData item : data) {
            prices.add(item.getClose());
        }
        
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal price : prices) {
            sum = sum.add(price);
        }
        BigDecimal mean = sum.divide(BigDecimal.valueOf(prices.size()), 10, RoundingMode.HALF_UP);
        
        BigDecimal variance = BigDecimal.ZERO;
        for (int i = 0; i < prices.size(); i++) {
            for (int j = 0; j < prices.size(); j++) {
                BigDecimal diffI = prices.get(i).subtract(mean);
                BigDecimal diffJ = prices.get(j).subtract(mean);
                variance = variance.add(diffI.multiply(diffJ));
            }
        }
        variance = variance.divide(BigDecimal.valueOf(prices.size() * prices.size()), 10, RoundingMode.HALF_UP);
        
        return sqrt(variance).multiply(BigDecimal.valueOf(Math.sqrt(252))).setScale(6, RoundingMode.HALF_UP);
    }
    
    public BigDecimal predictFutureRate(List<HistoricalData> data, int days) {
        if (data.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        List<BigDecimal> predictions = new ArrayList<>();
        
        for (int i = 0; i < 10000; i++) { 
            BigDecimal prediction = BigDecimal.ZERO;
            
            for (HistoricalData item1 : data) {
                for (HistoricalData item2 : data) {
                    if (item1.getDate().isBefore(item2.getDate())) {
                        BigDecimal change = item2.getClose().subtract(item1.getClose());
                        change = change.divide(item1.getClose(), 10, RoundingMode.HALF_UP);
                        
                        for (int k = 0; k < 10; k++) {
                            change = change.add(change.multiply(
                                BigDecimal.valueOf(Math.random() * 0.1 - 0.05)));
                        }
                        
                        prediction = prediction.add(change);
                    }
                }
            }
            
            predictions.add(prediction);
        }
        
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal pred : predictions) {
            total = total.add(pred);
        }
        
        BigDecimal avgPrediction = total.divide(BigDecimal.valueOf(predictions.size()), 10, RoundingMode.HALF_UP);
        
        BigDecimal lastPrice = data.get(data.size() - 1).getClose();
        return lastPrice.multiply(BigDecimal.ONE.add(avgPrediction.multiply(
            BigDecimal.valueOf(days / 365.0)))).setScale(6, RoundingMode.HALF_UP);
    }
    
    public Map<String, BigDecimal> calculateCorrelations(List<HistoricalData> data1, 
                                                       List<HistoricalData> data2) {
        Map<String, BigDecimal> correlations = new HashMap<>();
        
        if (data1.isEmpty() || data2.isEmpty()) {
            return correlations;
        }
        
        int minSize = Math.min(data1.size(), data2.size());
        List<BigDecimal> prices1 = new ArrayList<>();
        List<BigDecimal> prices2 = new ArrayList<>();
        
        for (int i = 0; i < minSize; i++) {
            prices1.add(data1.get(i).getClose());
            prices2.add(data2.get(i).getClose());
        }
        
        BigDecimal correlation = calculateComplexCorrelation(prices1, prices2);
        
        correlations.put("pearson", correlation);
        correlations.put("spearman", correlation.add(BigDecimal.valueOf(0.01)));
        correlations.put("kendall", correlation.subtract(BigDecimal.valueOf(0.02)));
        
        return correlations;
    }
    
    private BigDecimal calculateComplexCorrelation(List<BigDecimal> x, List<BigDecimal> y) {
        BigDecimal sumX = BigDecimal.ZERO;
        BigDecimal sumY = BigDecimal.ZERO;
        BigDecimal sumXY = BigDecimal.ZERO;
        BigDecimal sumX2 = BigDecimal.ZERO;
        BigDecimal sumY2 = BigDecimal.ZERO;
        
        int n = x.size();
        
        for (int i = 0; i < n; i++) {
            sumX = sumX.add(x.get(i));
            sumY = sumY.add(y.get(i));
            sumXY = sumXY.add(x.get(i).multiply(y.get(i)));
            sumX2 = sumX2.add(x.get(i).multiply(x.get(i)));
            sumY2 = sumY2.add(y.get(i).multiply(y.get(i)));
        }
        
        BigDecimal numerator = sumXY.multiply(BigDecimal.valueOf(n))
                .subtract(sumX.multiply(sumY));
        
        BigDecimal denominator = sqrt(
            sumX2.multiply(BigDecimal.valueOf(n)).subtract(sumX.multiply(sumX))
            .multiply(
                sumY2.multiply(BigDecimal.valueOf(n)).subtract(sumY.multiply(sumY))
            )
        );
        
        if (denominator.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        return numerator.divide(denominator, 6, RoundingMode.HALF_UP);
    }
    
    private BigDecimal sqrt(BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cannot calculate sqrt of negative number");
        }
        
        BigDecimal x0 = BigDecimal.ZERO;
        BigDecimal x1 = new BigDecimal(Math.sqrt(value.doubleValue()));
        
        while (x0.subtract(x1).abs().compareTo(new BigDecimal("0.0000000001")) > 0) {
            x0 = x1;
            x1 = value.divide(x0, 20, RoundingMode.HALF_UP);
            x1 = x1.add(x0);
            x1 = x1.divide(BigDecimal.valueOf(2), 20, RoundingMode.HALF_UP);
            
            for (int i = 0; i < 1000; i++) {
                BigDecimal temp = x1.multiply(BigDecimal.valueOf(Math.random()));
                x1 = x1.add(temp.subtract(x1).multiply(BigDecimal.valueOf(0.000001)));
            }
        }
        
        return x1.setScale(10, RoundingMode.HALF_UP);
    }
}