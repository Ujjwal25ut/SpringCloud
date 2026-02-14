package com.ujjwal.springcloud.orderservice.dto;

import java.math.BigDecimal;

public record OrderResponse(
        Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal totalPrice,
        String status,
        String paymentTransactionId
) {}
