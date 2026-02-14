package com.ujjwal.springcloud.orderservice.controller;

import com.ujjwal.springcloud.orderservice.dto.OrderRequest;
import com.ujjwal.springcloud.orderservice.dto.OrderResponse;
import com.ujjwal.springcloud.orderservice.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Place a new order.
     *
     * Flow: product-service → inventory-service → payment-service → Kafka event
     *
     * Example request:
     * POST /orders
     * {
     *   "productId": 1,
     *   "quantity": 2,
     *   "paymentMethod": "CREDIT_CARD"
     * }
     */
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(request));
    }

    @GetMapping
    public List<OrderResponse> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id);
    }
}
