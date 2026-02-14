package com.ujjwal.springcloud.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Global Logging Filter — Cross-Cutting Concern
 *
 * This filter runs for EVERY request passing through the Gateway.
 * It logs the request path and timing information.
 *
 * FILTER ORDERING:
 * - Filters are ordered by the getOrder() value (lower = earlier)
 * - Pre-filters execute before routing (authentication, logging, rate limiting)
 * - Post-filters execute after receiving the response (add headers, transform body)
 *
 * INTERVIEW POINTS:
 * - GlobalFilter applies to ALL routes; GatewayFilter applies to specific routes
 * - The Gateway filter chain is similar to Servlet filters but reactive
 * - Use ServerWebExchange (not HttpServletRequest) because Gateway is reactive
 */
@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().toString();
        String method = exchange.getRequest().getMethod().name();
        long startTime = System.currentTimeMillis();

        log.info("Incoming request: {} {}", method, path);

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long duration = System.currentTimeMillis() - startTime;
            int statusCode = exchange.getResponse().getStatusCode() != null
                    ? exchange.getResponse().getStatusCode().value()
                    : 0;
            log.info("Response: {} {} -> {} ({}ms)", method, path, statusCode, duration);
        }));
    }

    @Override
    public int getOrder() {
        return -1; // Execute before other filters
    }
}
