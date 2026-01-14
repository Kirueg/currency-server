package com.example.servicea.service;

import com.example.servicea.dto.CurrencyRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class CurrencyClientService {
    
    private final WebClient webClient;
    
    public Mono<Object> getCurrencyRate(CurrencyRequest request) {
        return webClient.get()
                .uri("/api/currency/rate?from={from}&to={to}", 
                     request.getFrom(), request.getTo())
                .retrieve()
                .bodyToMono(Object.class)
                .onErrorResume(e -> Mono.just(Map.of(
                    "error", e.getMessage(),
                    "from", request.getFrom(),
                    "to", request.getTo(),
                    "status", "ERROR"
                )));
    }
    
    public Mono<Object> getAvailableCurrencies() {
        return webClient.get()
                .uri("/api/currency/currencies")
                .retrieve()
                .bodyToMono(Object.class);
    }
}