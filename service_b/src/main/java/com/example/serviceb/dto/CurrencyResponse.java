package com.example.serviceb.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyResponse {
    private String baseCurrency;
    private String targetCurrency;
    private BigDecimal currentRate;
    private BigDecimal predictedRate;
    private BigDecimal volatility;
    private Map<String, BigDecimal> correlations;
    private LocalDateTime calculatedAt;
    private Long processingTimeMs;
    
    // Явные геттеры
    public String getBaseCurrency() { return baseCurrency; }
    public String getTargetCurrency() { return targetCurrency; }
    public BigDecimal getCurrentRate() { return currentRate; }
    public BigDecimal getPredictedRate() { return predictedRate; }
    public BigDecimal getVolatility() { return volatility; }
    public Map<String, BigDecimal> getCorrelations() { return correlations; }
    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public Long getProcessingTimeMs() { return processingTimeMs; }
    
    // Сеттеры
    public void setBaseCurrency(String baseCurrency) { this.baseCurrency = baseCurrency; }
    public void setTargetCurrency(String targetCurrency) { this.targetCurrency = targetCurrency; }
    public void setCurrentRate(BigDecimal currentRate) { this.currentRate = currentRate; }
    public void setPredictedRate(BigDecimal predictedRate) { this.predictedRate = predictedRate; }
    public void setVolatility(BigDecimal volatility) { this.volatility = volatility; }
    public void setCorrelations(Map<String, BigDecimal> correlations) { this.correlations = correlations; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
    public void setProcessingTimeMs(Long processingTimeMs) { this.processingTimeMs = processingTimeMs; }
}
