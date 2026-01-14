package com.example.servicea.controller;

import com.example.servicea.dto.CurrencyRequest;
import com.example.servicea.service.CurrencyClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class CurrencyClientController {
    
    private final CurrencyClientService currencyClientService;
    
    @GetMapping("/rate")
    public Mono<Object> getRate(@RequestParam String from, 
                                @RequestParam String to) {
        log.info("Requesting currency rate from {} to {}", from, to);
        
        CurrencyRequest request = new CurrencyRequest();
        request.setFrom(from);
        request.setTo(to);
        
        return currencyClientService.getCurrencyRate(request)
                .doOnSuccess(result -> 
                    log.info("Successfully received rate: {}", result))
                .doOnError(error -> 
                    log.error("Error getting rate: {}", error.getMessage()));
    }
    
    @GetMapping("/currencies")
    public Mono<Object> getCurrencies() {
        log.info("Requesting available currencies");
        return currencyClientService.getAvailableCurrencies();
    }
    
    @GetMapping("/health")
    public Mono<Map<String, String>> health() {
        return Mono.just(Map.of(
            "status", "UP",
            "service", "Currency Client Service A",
            "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }
    
    @GetMapping("/simple-analysis")
    public Mono<Map<String, Object>> getSimpleAnalysis(
            @RequestParam(defaultValue = "USD") String base,
            @RequestParam(defaultValue = "EUR,GBP,JPY") String currencies) {
        
        log.info("Simple analysis for base: {}, currencies: {}", base, currencies);
        
        List<String> currencyList = Arrays.asList(currencies.split(","));
        
        // Создаем Flux для параллельных запросов
        return Flux.fromIterable(currencyList)
                .flatMap(currency -> 
                    getRate(base, currency)
                        .onErrorResume(e -> Mono.just(Map.of(
                            "currency", currency,
                            "error", e.getMessage(),
                            "status", "ERROR"
                        )))
                )
                .collectList()
                .map(results -> Map.of(
                    "baseCurrency", base,
                    "targetCurrencies", currencyList,
                    "analysisType", "simple",
                    "results", results,
                    "timestamp", System.currentTimeMillis()
                ));
    }
    
    @GetMapping("/demo")
    public Mono<Map<String, Object>> demo() {
        log.info("Demo endpoint called");
        
        return getRate("USD", "EUR")
                .map(rate -> Map.of(
                    "demo", "Currency Exchange Service Demo",
                    "exampleRequest", "GET /api/rate?from=USD&to=EUR",
                    "exampleResponse", rate,
                    "availableEndpoints", List.of("/rate", "/currencies", "/health", "/simple-analysis")
                ));
    }
    
    @GetMapping("/test")
    public Mono<String> test() {
        return Mono.just("Service A is working! Try /api/rate?from=USD&to=EUR");
    }
}