package com.example.servicea.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {
    
    private final WebClient webClient;
    
    public ApiController(WebClient webClient) {
        this.webClient = webClient;
    }
    
    @GetMapping("/health")
    public Mono<Map<String, String>> health() {
        System.out.println("Health check requested");
        return Mono.just(Map.of(
            "status", "UP",
            "service", "Currency Client Service A",
            "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }
    
    @GetMapping("/rate")
    public Mono<Object> getRate(@RequestParam String from, 
                                @RequestParam String to) {
        System.out.println("Requesting currency rate from " + from + " to " + to);
        
        return webClient.get()
                .uri("/api/currency/rate?from={from}&to={to}", from, to)
                .retrieve()
                .bodyToMono(Object.class)
                .doOnSuccess(result -> 
                    System.out.println("Successfully received rate: " + result))
                .doOnError(error -> 
                    System.out.println("Error getting rate: " + error.getMessage()))
                .onErrorResume(e -> Mono.just(Map.of(
                    "error", e.getMessage(),
                    "from", from,
                    "to", to,
                    "status", "ERROR"
                )));
    }
    
    @GetMapping("/currencies")
    public Mono<Object> getCurrencies() {
        System.out.println("Requesting available currencies");
        
        return webClient.get()
                .uri("/api/currency/currencies")
                .retrieve()
                .bodyToMono(Object.class)
                .doOnError(error -> 
                    System.out.println("Error getting currencies: " + error.getMessage()));
    }
    
    @GetMapping("/simple-analysis")
    public Mono<Map<String, Object>> getSimpleAnalysis(
            @RequestParam(defaultValue = "USD") String base,
            @RequestParam(defaultValue = "EUR,GBP,JPY") String currencies) {
        
        System.out.println("Simple analysis for base: " + base + ", currencies: " + currencies);
        
        List<String> currencyList = Arrays.asList(currencies.split(","));
        
        // Собираем курсы для всех валют
        return Mono.just(Map.of(
            "baseCurrency", base,
            "targetCurrencies", currencyList,
            "analysisType", "simple",
            "recommendation", "Use /rate endpoint for detailed rates",
            "availableEndpoints", List.of("/rate", "/currencies", "/health", "/demo"),
            "timestamp", System.currentTimeMillis()
        ));
    }
    
    @GetMapping("/demo")
    public Mono<Map<String, Object>> demo() {
        System.out.println("Demo endpoint called");
        
        // Демо-сценарий: получаем курс USD/EUR
        return getRate("USD", "EUR")
                .map(rate -> Map.of(
                    "demo", "Currency Exchange Service Demo",
                    "exampleRequest", "GET /api/rate?from=USD&to=EUR",
                    "exampleResponse", rate,
                    "features", List.of(
                        "WebClient-based requests",
                        "Reactive programming (Mono/Flux)",
                        "Error handling with retry",
                        "Timeout configuration",
                        "Inefficient calculations for profiling"
                    )
                ));
    }
    
    @GetMapping("/test")
    public Mono<String> test() {
        return Mono.just("Service A is working! Try /api/rate?from=USD&to=EUR");
    }
}
