package com.manu.auth_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:authdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=false",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.cloud.discovery.enabled=false",
		"spring.cloud.compatibility-verifier.enabled=false",
		"eureka.client.enabled=false",
		"app.jwt.secret=your-secret-key-should-be-at-least-256-bits-long-minimum-32-characters"
})
class AuthServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
