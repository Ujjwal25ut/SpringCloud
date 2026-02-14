package com.ujjwal.springcloud.paymentservice.service;

import com.ujjwal.springcloud.paymentservice.dto.PaymentRequest;
import com.ujjwal.springcloud.paymentservice.dto.PaymentResponse;
import com.ujjwal.springcloud.paymentservice.model.Payment;
import com.ujjwal.springcloud.paymentservice.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Processing payment for order: {}, amount: {}", request.orderId(), request.amount());

        Payment payment = new Payment(request.orderId(), request.amount(), request.paymentMethod());

        // Simulate payment processing
        // In a real scenario, this would integrate with Stripe, PayPal, etc.
        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        payment.setTransactionId(transactionId);
        payment.setStatus(Payment.PaymentStatus.COMPLETED);

        Payment saved = paymentRepository.save(payment);
        log.info("Payment completed. Transaction ID: {}", transactionId);

        return toResponse(saved);
    }

    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount(),
                payment.getStatus().name(),
                payment.getTransactionId(),
                payment.getPaymentMethod()
        );
    }
}
