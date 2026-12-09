package br.com.literalura;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@org.springframework.context.annotation.Import(br.com.literalura.security.LegacyRegressionSecurity.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@org.springframework.test.context.TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:literalura_requestid",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class RequestIdLoggingFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveGerarIdentificadorUnicoPorRequisicao() throws Exception {

        String primeiro = mockMvc.perform(get("/autores"))
                .andExpect(status().isOk())
                .andReturn().getResponse()
                .getHeader("X-Request-ID");

        String segundo = mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andReturn().getResponse()
                .getHeader("X-Request-ID");

        assertNotNull(primeiro);
        assertNotNull(segundo);

        assertDoesNotThrow(() -> UUID.fromString(primeiro));
        assertDoesNotThrow(() -> UUID.fromString(segundo));

        assertNotEquals(primeiro, segundo);
    }

    @Test
    void naoDeveConfiarEmIdentificadorEnviadoPeloCliente() throws Exception {

        String recebido = mockMvc.perform(
                    get("/autores")
                        .header("X-Request-ID", "identificador-externo")
                )
                .andExpect(status().isOk())
                .andReturn().getResponse()
                .getHeader("X-Request-ID");

        assertNotNull(recebido);
        assertNotEquals("identificador-externo", recebido);
        assertDoesNotThrow(() -> UUID.fromString(recebido));
    }
}
