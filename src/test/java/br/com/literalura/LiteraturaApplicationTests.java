package br.com.literalura;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@org.springframework.context.annotation.Import(br.com.literalura.security.LegacyRegressionSecurity.class)
@SpringBootTest
@ActiveProfiles("test")   // força o uso do application-test.properties
class LiteraturaApplicationTests {

    @Test
    void contextLoads() {
        // Verifica se o contexto Spring Boot carrega corretamente
    }
}



