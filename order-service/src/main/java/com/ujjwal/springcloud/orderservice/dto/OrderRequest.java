package com.ujjwal.springcloud.orderservice.dto;

public record OrderRequest(
        Long productId,
        Integer quantity,
        String paymentMethod
) {}
