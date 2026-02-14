package com.ujjwal.springcloud.serviceregistry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka Server — Service Registry Pattern
 *
 * WHY: In a microservices architecture, services need to discover each other dynamically.
 * Hardcoding URLs is fragile — services may scale up/down, change ports, or move hosts.
 *
 * HOW IT WORKS:
 * 1. Each microservice registers itself with Eureka on startup (heartbeat every 30s)
 * 2. When Service A needs to call Service B, it asks Eureka for B's current instances
 * 3. Client-side load balancing (Spring Cloud LoadBalancer) picks one instance
 * 4. If a service stops sending heartbeats, Eureka evicts it after 90s
 *
 * INTERVIEW POINTS:
 * - Eureka is AP in CAP theorem (favors Availability over Consistency)
 * - Self-preservation mode: if >15% of instances miss heartbeats, Eureka assumes
 *   a network partition and stops evicting (prevents cascading failures)
 * - Alternative: Consul (CP), Kubernetes service discovery
 */
@SpringBootApplication
@EnableEurekaServer
public class ServiceRegistryApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceRegistryApplication.class, args);
    }
}
