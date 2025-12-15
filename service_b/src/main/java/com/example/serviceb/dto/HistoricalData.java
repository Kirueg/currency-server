package com.example.serviceb.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistoricalData {
    private LocalDate date;
    private String currency;
    private BigDecimal open;
    private BigDecimal high;
    private BigDecimal low;
    private BigDecimal close;
    private BigDecimal volume;
    
    // Явно объявляем геттеры для ясности
    public BigDecimal getClose() { return close; }
    public BigDecimal getOpen() { return open; }
    public BigDecimal getHigh() { return high; }
    public BigDecimal getLow() { return low; }
    public String getCurrency() { return currency; }
    public LocalDate getDate() { return date; }
    public BigDecimal getVolume() { return volume; }
    
    // Сеттеры
    public void setClose(BigDecimal close) { this.close = close; }
    public void setOpen(BigDecimal open) { this.open = open; }
    public void setHigh(BigDecimal high) { this.high = high; }
    public void setLow(BigDecimal low) { this.low = low; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setVolume(BigDecimal volume) { this.volume = volume; }
}
