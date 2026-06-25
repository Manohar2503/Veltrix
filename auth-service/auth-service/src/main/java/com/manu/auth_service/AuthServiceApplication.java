package com.manu.auth_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.manu.auth_service", "com.manu.common.exception"})
@OpenAPIDefinition(
	info = @Info(
		title = "Auth Service API",
		version = "1.0.0",
		description = "Authentication and authorization service using JWT",
		contact = @Contact(name = "Manu Kumar", email = "manu@veltrix.com")
	),
	servers = {
		@Server(url = "http://localhost:8082", description = "Auth Service (Local)"),
		@Server(url = "http://localhost:8080", description = "API Gateway (Local)")
	}
)
public class AuthServiceApplication {

	public static void main(String[] args) {

		SpringApplication.run(AuthServiceApplication.class, args);
	}

}
