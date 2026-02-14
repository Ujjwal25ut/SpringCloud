package com.ujjwal.springcloud.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign Client for Inventory Service
 *
 * This client is protected by:
 * - Circuit Breaker: Opens when inventory-service is down
 * - Retry: Retries transient failures up to 3 times
 * - Bulkhead: Limits concurrent calls to prevent thread exhaustion
 */
@FeignClient(name = "inventory-service")
public interface InventoryClient {

    @GetMapping("/inventory/{productId}")
    InventoryResponse checkStock(@PathVariable("productId") Long productId);

    @PostMapping("/inventory/{productId}/deduct")
    InventoryResponse deductStock(@PathVariable("productId") Long productId, @RequestParam("quantity") Integer quantity);

    record InventoryResponse(Long id, Long productId, Integer quantity, boolean inStock) {}
}
