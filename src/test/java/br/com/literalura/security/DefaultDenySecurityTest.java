package br.com.literalura.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:literalura_default_deny",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "literalura.kafka.enabled=false",
    "spring.kafka.listener.auto-startup=false",
    "spring.kafka.bootstrap-servers=127.0.0.1:1"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DefaultDenySecurityTest {

    @Autowired
    MockMvc mvc;

    @Test
    void booksAreDeniedWithoutSecurityProfile()
        throws Exception {

        mvc.perform(get("/livros"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void loginIsDeniedWithoutSecurityProfile()
        throws Exception {

        mvc.perform(
            post("/api/v1/auth/login")
                .contentType("application/json")
                .content("{}")
        ).andExpect(status().isUnauthorized());
    }
}