package com.ujjwal.springcloud.orderservice.service;

import com.ujjwal.springcloud.orderservice.client.InventoryClient;
import com.ujjwal.springcloud.orderservice.client.PaymentClient;
import com.ujjwal.springcloud.orderservice.client.ProductClient;
import com.ujjwal.springcloud.orderservice.dto.OrderEvent;
import com.ujjwal.springcloud.orderservice.dto.OrderRequest;
import com.ujjwal.springcloud.orderservice.dto.OrderResponse;
import com.ujjwal.springcloud.orderservice.model.Order;
import com.ujjwal.springcloud.orderservice.repository.OrderRepository;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Order Service — Demonstrates all Resilience4j patterns
 *
 * ANNOTATION ORDER MATTERS (outermost → innermost):
 * Bulkhead → RateLimiter → CircuitBreaker → Retry → actual call
 *
 * This means:
 * 1. Bulkhead checks if there's a free thread slot
 * 2. Rate Limiter checks if we're within the rate limit
 * 3. Circuit Breaker checks if the circuit is closed
 * 4. Retry attempts the call (up to max-attempts)
 * 5. Actual Feign call executes
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;
    private final PaymentClient paymentClient;
    private final StreamBridge streamBridge;

    public OrderService(OrderRepository orderRepository,
                        ProductClient productClient,
                        InventoryClient inventoryClient,
                        PaymentClient paymentClient,
                        StreamBridge streamBridge) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.inventoryClient = inventoryClient;
        this.paymentClient = paymentClient;
        this.streamBridge = streamBridge;
    }

    /**
     * Place an order — the main orchestration flow:
     * 1. Fetch product details (Feign → product-service)
     * 2. Check & deduct inventory (Feign → inventory-service, with Circuit Breaker)
     * 3. Process payment (Feign → payment-service, with Circuit Breaker)
     * 4. Save order
     * 5. Publish event to Kafka (Spring Cloud Stream)
     */
    @Transactional
    @RateLimiter(name = "orderService", fallbackMethod = "rateLimitFallback")
    public OrderResponse placeOrder(OrderRequest request) {
        log.info("Placing order for product: {}, quantity: {}", request.productId(), request.quantity());

        // Step 1: Get product details
        ProductClient.ProductResponse product = productClient.getProductById(request.productId());
        log.info("Product found: {} (price: {})", product.name(), product.price());

        // Step 2: Check and deduct inventory (with circuit breaker + retry + bulkhead)
        InventoryClient.InventoryResponse inventory = deductInventory(request.productId(), request.quantity());
        log.info("Inventory deducted. Remaining: {}", inventory.quantity());

        // Step 3: Calculate total and create order
        var totalPrice = product.price().multiply(java.math.BigDecimal.valueOf(request.quantity()));
        Order order = new Order(request.productId(), request.quantity(), totalPrice);
        order = orderRepository.save(order);

        // Step 4: Process payment (with circuit breaker)
        try {
            PaymentClient.PaymentResponse payment = processPayment(
                    order.getId(), totalPrice, request.paymentMethod());
            order.setStatus(Order.OrderStatus.CONFIRMED);
            order.setPaymentTransactionId(payment.transactionId());
            log.info("Payment successful. Transaction: {}", payment.transactionId());
        } catch (Exception e) {
            order.setStatus(Order.OrderStatus.PAYMENT_FAILED);
            log.error("Payment failed for order: {}", order.getId(), e);
        }

        order = orderRepository.save(order);

        // Step 5: Publish order event to Kafka
        publishOrderEvent(order, product.name());

        return toResponse(order, product.name());
    }

    /**
     * CIRCUIT BREAKER + RETRY + BULKHEAD on inventory calls
     *
     * If inventory-service is down:
     * - Retry attempts 3 times with 1s wait
     * - After 50% failure rate (in sliding window of 10), circuit OPENS
     * - For 10 seconds, all calls go directly to fallback (fail-fast)
     * - After 10s, circuit goes to HALF-OPEN and allows 3 test calls
     * - If test calls succeed → circuit CLOSES; if they fail → circuit re-OPENS
     */
    @CircuitBreaker(name = "inventoryService", fallbackMethod = "inventoryFallback")
    @Retry(name = "inventoryService")
    @Bulkhead(name = "inventoryService")
    public InventoryClient.InventoryResponse deductInventory(Long productId, Integer quantity) {
        return inventoryClient.deductStock(productId, quantity);
    }

    @CircuitBreaker(name = "paymentService", fallbackMethod = "paymentFallback")
    @Retry(name = "paymentService")
    public PaymentClient.PaymentResponse processPayment(Long orderId, java.math.BigDecimal amount, String paymentMethod) {
        return paymentClient.processPayment(new PaymentClient.PaymentRequest(orderId, amount, paymentMethod));
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(order -> toResponse(order, null))
                .toList();
    }

    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
        return toResponse(order, null);
    }

    // ============================================================
    // FALLBACK METHODS
    // ============================================================
    // Fallbacks provide graceful degradation when a service is down.
    // They must have the same signature + an extra Throwable parameter.

    private InventoryClient.InventoryResponse inventoryFallback(Long productId, Integer quantity, Throwable t) {
        log.error("Circuit breaker triggered for inventory-service. Product: {}, Error: {}", productId, t.getMessage());
        throw new RuntimeException("Inventory service is currently unavailable. Please try again later.");
    }

    private PaymentClient.PaymentResponse paymentFallback(Long orderId, java.math.BigDecimal amount, String paymentMethod, Throwable t) {
        log.error("Circuit breaker triggered for payment-service. Order: {}, Error: {}", orderId, t.getMessage());
        throw new RuntimeException("Payment service is currently unavailable. Please try again later.");
    }

    private OrderResponse rateLimitFallback(OrderRequest request, Throwable t) {
        log.warn("Rate limit exceeded for order placement. Product: {}", request.productId());
        throw new RuntimeException("Too many order requests. Please try again later.");
    }

    private void publishOrderEvent(Order order, String productName) {
        OrderEvent event = new OrderEvent(
                order.getId(),
                order.getProductId(),
                productName,
                order.getQuantity(),
                order.getTotalPrice(),
                order.getStatus().name(),
                "ORDER_PLACED"
        );
        boolean sent = streamBridge.send("orderEvent-out-0", event);
        log.info("Order event published to Kafka: {} (sent: {})", event, sent);
    }

    private OrderResponse toResponse(Order order, String productName) {
        return new OrderResponse(
                order.getId(),
                order.getProductId(),
                productName,
                order.getQuantity(),
                order.getTotalPrice(),
                order.getStatus().name(),
                order.getPaymentTransactionId()
        );
    }
}
