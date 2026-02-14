package com.ujjwal.springcloud.paymentservice.dto;

import java.math.BigDecimal;

public record PaymentResponse(
        Long id,
        Long orderId,
        BigDecimal amount,
        String status,
        String transactionId,
        String paymentMethod
) {}
