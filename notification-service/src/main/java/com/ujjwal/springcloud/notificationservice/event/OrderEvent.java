package com.ujjwal.springcloud.notificationservice.event;

import java.math.BigDecimal;

public record OrderEvent(
        Long orderId,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal totalPrice,
        String status,
        String eventType
) {}
