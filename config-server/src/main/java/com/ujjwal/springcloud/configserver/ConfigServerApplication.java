package com.ujjwal.springcloud.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Config Server — Externalized Configuration Pattern
 *
 * WHY: In microservices, each service has its own configuration (DB URLs, feature flags,
 * timeouts, etc.). Managing configs across 10+ services is a nightmare without centralization.
 *
 * HOW IT WORKS:
 * 1. Config Server stores configurations for all services (here: native filesystem)
 * 2. On startup, each service fetches its config from Config Server
 * 3. Config can be refreshed at runtime via POST /actuator/refresh (no restart!)
 * 4. With Spring Cloud Bus + Kafka, one refresh propagates to ALL instances
 *
 * CONFIG RESOLUTION ORDER:
 * - application.yml (shared across all services)
 * - {service-name}.yml (service-specific)
 * - {service-name}-{profile}.yml (environment-specific)
 *
 * INTERVIEW POINTS:
 * - Config Server can use Git, filesystem (native), Vault, or JDBC as backends
 * - @RefreshScope beans are re-created when config is refreshed
 * - In production, use Git backend + webhooks for automatic refresh
 * - Encrypt sensitive values using /encrypt endpoint + symmetric/asymmetric keys
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
