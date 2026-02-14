package com.ujjwal.springcloud.notificationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Notification Service — Event-Driven / Pub-Sub Pattern
 *
 * WHY EVENT-DRIVEN:
 * - Order-service doesn't need to wait for notification to be sent (async)
 * - If notification-service is down, messages are retained in Kafka
 * - New consumers can be added without changing the producer
 * - Example: Add analytics-service, audit-service — all subscribe to same topic
 *
 * SPRING CLOUD STREAM:
 * - Abstraction over messaging systems (Kafka, RabbitMQ, etc.)
 * - Uses functional programming model: Consumer<T>, Supplier<T>, Function<T,R>
 * - Binding: connects your function to a Kafka topic/RabbitMQ queue
 * - Consumer groups: ensures each message is processed by only one instance
 *
 * INTERVIEW POINTS:
 * - Consumer Group: If 3 instances of notification-service are running,
 *   only ONE instance processes each message (no duplicates)
 * - DLQ (Dead Letter Queue): Failed messages can be sent to a DLQ for retry
 * - Partitioning: Kafka partitions enable parallel processing within a topic
 * - At-least-once delivery: Messages may be redelivered — make handlers idempotent
 */
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
