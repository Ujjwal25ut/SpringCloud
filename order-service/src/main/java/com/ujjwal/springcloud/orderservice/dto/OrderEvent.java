package com.ujjwal.springcloud.orderservice.dto;

import java.math.BigDecimal;

/**
 * Event published to Kafka when an order is placed.
 * Consumed by notification-service (and potentially other services).
 *
 * EVENT-DRIVEN ARCHITECTURE:
 * - Producer (order-service) publishes events without knowing who consumes them
 * - Consumer (notification-service) subscribes to the topic
 * - Loose coupling: services don't depend on each other directly
 * - Scalability: add new consumers without changing the producer
 */
public record OrderEvent(
        Long orderId,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal totalPrice,
        String status,
        String eventType  // ORDER_PLACED, ORDER_CANCELLED, etc.
) {}
