package com.manu.api_gateway.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * API Gateway - Single entry point for all clients
 *
 * Responsibilities:
 * 1. Route requests to appropriate microservices
 * 2. Validate JWT tokens
 * 3. Rate limiting
 * 4. Request logging
 * 5. Handle CORS
 *
 * Real-world analogy:
 * Think of this as a hotel concierge:
 * - Client: "I want to book a room"
 * - Concierge (Gateway): Sends to booking service
 * - Client: "I want to pay"
 * - Concierge (Gateway): Sends to payment service
 *
 * Clients don't know internal hotel structure (microservices)
 * They only know the concierge's number (gateway URL)
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
@EnableDiscoveryClient
@ComponentScan("com.manu")
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
