package com.ujjwal.springcloud.notificationservice.listener;

import com.ujjwal.springcloud.notificationservice.event.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

/**
 * Kafka Event Listener — Spring Cloud Stream Functional Model
 *
 * HOW SPRING CLOUD STREAM BINDING WORKS:
 * 1. Define a @Bean of type Consumer<T> (or Function<T,R> or Supplier<T>)
 * 2. Bean name becomes the binding name: "orderEventConsumer-in-0"
 *    - "orderEventConsumer" = bean name
 *    - "-in-0" = input, index 0
 * 3. In application.yml, bind this to a Kafka topic:
 *    spring.cloud.stream.bindings.orderEventConsumer-in-0.destination=order-events
 *
 * WHY FUNCTIONAL MODEL (vs @StreamListener):
 * - @StreamListener is deprecated in Spring Cloud Stream 4.x
 * - Functional model is simpler, testable, and aligns with Java functional interfaces
 * - Each function is a separate bean — easy to compose and unit test
 *
 * INTERVIEW POINTS:
 * - Consumer<T>: Receives messages (sink)
 * - Supplier<T>: Produces messages (source)
 * - Function<T,R>: Receives and produces messages (processor)
 * - Multiple functions: spring.cloud.function.definition=func1;func2
 */
@Configuration
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    @Bean
    public Consumer<OrderEvent> orderEventConsumer() {
        return event -> {
            log.info("========================================");
            log.info("NOTIFICATION: New Order Event Received!");
            log.info("Order ID    : {}", event.orderId());
            log.info("Product     : {} (ID: {})", event.productName(), event.productId());
            log.info("Quantity    : {}", event.quantity());
            log.info("Total Price : {}", event.totalPrice());
            log.info("Status      : {}", event.status());
            log.info("Event Type  : {}", event.eventType());
            log.info("========================================");

            // In a real application, this would:
            // - Send an email confirmation to the customer
            // - Send an SMS notification
            // - Push a mobile notification
            // - Update a real-time dashboard via WebSocket
        };
    }
}
