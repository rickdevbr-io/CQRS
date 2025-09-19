package com.santander.cqrs;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.data.redis.host=localhost",
    "spring.data.redis.port=6370" // Porta diferente para evitar conflito
})
class CqrsBankingApplicationTests {

    @Test
    void contextLoads() {
        // Test that the Spring context loads successfully
    }

}
