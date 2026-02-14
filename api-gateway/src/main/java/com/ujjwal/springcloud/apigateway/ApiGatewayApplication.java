package com.ujjwal.springcloud.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API Gateway — Gateway / Facade Pattern
 *
 * WHY: Clients shouldn't know about individual microservice addresses.
 * The Gateway provides a single entry point, handling routing, security,
 * rate limiting, and other cross-cutting concerns.
 *
 * HOW IT WORKS:
 * 1. Client sends request to Gateway (e.g., GET /api/products)
 * 2. Gateway matches the request against route predicates (Path, Header, Method, etc.)
 * 3. Pre-filters execute (logging, auth, rate limiting)
 * 4. Request is forwarded to the target service (resolved via Eureka: lb://product-service)
 * 5. Post-filters execute on the response (add headers, transform body)
 *
 * SPRING CLOUD GATEWAY vs ZUUL:
 * - Gateway is built on Project Reactor (non-blocking, reactive) — much better performance
 * - Zuul 1 was blocking (servlet-based), Zuul 2 was async but Netflix stopped supporting it
 * - Gateway supports WebSocket, SSE, and reactive streams natively
 *
 * INTERVIEW POINTS:
 * - Gateway uses Netty (not Tomcat) — cannot use Spring MVC with it
 * - Route predicates: Path, Host, Header, Cookie, Query, Method, After/Before/Between
 * - Filters: AddRequestHeader, AddResponseHeader, StripPrefix, CircuitBreaker, Retry
 * - lb:// prefix enables client-side load balancing via Eureka
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
