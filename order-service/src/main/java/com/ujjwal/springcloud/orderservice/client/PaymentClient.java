package com.ujjwal.springcloud.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;

@FeignClient(name = "payment-service")
public interface PaymentClient {

    @PostMapping("/payments")
    PaymentResponse processPayment(@RequestBody PaymentRequest request);

    record PaymentRequest(Long orderId, BigDecimal amount, String paymentMethod) {}
    record PaymentResponse(Long id, Long orderId, BigDecimal amount, String status, String transactionId, String paymentMethod) {}
}
