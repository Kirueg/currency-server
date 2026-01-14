package com.example.servicea.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;

@Component
@Slf4j
public class WebClientLoggingFilter {
    
    public static ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(request -> {
            log.info("Request: {} {}", request.method(), request.url());
            request.headers().forEach((name, values) -> 
                values.forEach(value -> log.debug("Header: {}={}", name, value)));
            return Mono.just(request);
        });
    }
    
    public static ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(response -> {
            log.info("Response status: {}", response.statusCode());
            return Mono.just(response);
        });
    }
    
    public static ExchangeFilterFunction logTiming() {
        return (request, next) -> {
            Instant start = Instant.now();
            return next.exchange(request)
                    .doOnSuccess(response -> {
                        Duration duration = Duration.between(start, Instant.now());
                        log.info("Request completed in {} ms", duration.toMillis());
                    })
                    .doOnError(error -> {
                        Duration duration = Duration.between(start, Instant.now());
                        log.error("Request failed after {} ms: {}", 
                                 duration.toMillis(), error.getMessage());
                    });
        };
    }
}