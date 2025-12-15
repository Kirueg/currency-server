package com.example.serviceb.controller;

import com.example.serviceb.dto.CurrencyResponse;
import com.example.serviceb.service.CurrencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/currency")
@RequiredArgsConstructor
@Slf4j
public class CurrencyController {
    
    private final CurrencyService currencyService;
    
    @GetMapping(value = "/rate", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<CurrencyResponse>> getCurrencyRate(
            @RequestParam String from,
            @RequestParam String to) {
        
        log.info("Получен запрос курса валют от {} к {}", from, to);
        
        return currencyService.calculateCurrencyRate(from, to)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> {
                    log.error("Ошибка обработки запроса курса", e);
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                })
                .doOnSuccess(response -> 
                    log.info("Успешно обработан запрос курса от {} к {}", from, to));
    }
    
    @GetMapping(value = "/currencies", produces = MediaType.TEXT_PLAIN_VALUE)
    public Mono<ResponseEntity<String>> getAvailableCurrencies() {
        log.info("Получен запрос доступных валют");
        
        return currencyService.getAvailableCurrencies()
                .map(ResponseEntity::ok)
                .onErrorResume(e -> {
                    log.error("Ошибка получения валют", e);
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Ошибка получения валют"));
                });
    }
    
    @GetMapping("/health")
    public Mono<ResponseEntity<String>> healthCheck() {
        return Mono.just(ResponseEntity.ok("Service B работает"));
    }
}
