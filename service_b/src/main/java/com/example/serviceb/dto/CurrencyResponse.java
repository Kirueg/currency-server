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
}