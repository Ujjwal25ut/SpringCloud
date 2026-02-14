package com.ujjwal.springcloud.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Order Service — The orchestrator of the E-Commerce flow
 *
 * This service demonstrates multiple Spring Cloud patterns:
 *
 * 1. OPENFEIGN (Proxy Pattern):
 *    - Declarative REST clients using interfaces + annotations
 *    - No manual RestTemplate/WebClient code
 *    - Service discovery via Eureka (use service name instead of URL)
 *    - Automatic client-side load balancing
 *
 * 2. CIRCUIT BREAKER (Resilience4j):
 *    States: CLOSED → OPEN → HALF_OPEN → CLOSED
 *    - CLOSED: Normal operation, requests pass through
 *    - OPEN: After failure threshold exceeded, requests fail-fast with fallback
 *    - HALF_OPEN: After wait duration, allows limited requests to test recovery
 *
 * 3. RETRY PATTERN:
 *    - Automatically retries failed calls (transient failures)
 *    - Configurable max attempts + wait duration
 *    - Combined with Circuit Breaker: retry happens INSIDE the circuit
 *
 * 4. RATE LIMITER:
 *    - Controls how many requests per time window
 *    - Prevents overwhelming downstream services
 *
 * 5. BULKHEAD PATTERN:
 *    - Limits concurrent calls to a downstream service
 *    - Prevents one slow service from consuming all threads
 *    - Named after ship bulkheads that prevent flooding from spreading
 *
 * 6. EVENT-DRIVEN (Spring Cloud Stream):
 *    - Publishes order events to Kafka after successful order placement
 *    - Notification service consumes these events asynchronously
 */
@SpringBootApplication
@EnableFeignClients
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
