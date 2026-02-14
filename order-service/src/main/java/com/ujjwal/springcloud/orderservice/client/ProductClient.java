package com.ujjwal.springcloud.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;

/**
 * OpenFeign Client — Proxy Pattern
 *
 * WHY: Instead of manually writing RestTemplate/WebClient code with URL construction,
 * error handling, and serialization, Feign lets you define a client as an interface.
 *
 * HOW IT WORKS:
 * 1. @FeignClient("product-service") — Feign looks up "product-service" in Eureka
 * 2. Spring Cloud LoadBalancer picks one instance (client-side load balancing)
 * 3. Feign generates a proxy that makes HTTP calls matching the interface methods
 * 4. Request/response (de)serialization happens automatically via Jackson
 *
 * INTERVIEW POINTS:
 * - name = Eureka service name (NOT a URL) — enables service discovery
 * - Feign integrates with Resilience4j — circuit breakers wrap Feign calls
 * - Feign supports request interceptors (add auth headers, tracing IDs)
 * - Fallback: provide a fallback class for graceful degradation
 */
@FeignClient(name = "product-service")
public interface ProductClient {

    @GetMapping("/products/{id}")
    ProductResponse getProductById(@PathVariable("id") Long id);

    record ProductResponse(Long id, String name, String description, BigDecimal price, String category) {}
}
