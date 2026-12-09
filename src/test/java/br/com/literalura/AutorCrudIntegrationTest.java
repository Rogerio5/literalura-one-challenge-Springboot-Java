package br.com.literalura;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@org.springframework.context.annotation.Import(br.com.literalura.security.LegacyRegressionSecurity.class)
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:literalura_autor_crud",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.kafka.bootstrap-servers=127.0.0.1:1",
    "spring.kafka.listener.auto-startup=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AutorCrudIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String autorJson(String nome, int anoNascimento)
            throws Exception {

        return objectMapper.writeValueAsString(
            Map.of(
                "nome", nome,
                "anoNascimento", anoNascimento
            )
        );
    }

    private String nomeUnico() {
        return "Autor Teste " + UUID.randomUUID();
    }

    private long criarAutor(String nome) throws Exception {

        MvcResult result = mockMvc.perform(
                post("/autores")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(autorJson(nome, 1985))
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.nome").value(nome))
            .andExpect(jsonPath("$.anoNascimento").value(1985))
            .andReturn();

        long id = objectMapper.readTree(
            result.getResponse().getContentAsString()
        ).path("id").asLong();

        assertTrue(id > 0);

        return id;
    }

    @Test
    void deveListarAutores() throws Exception {

        criarAutor(nomeUnico());

        mockMvc.perform(get("/autores"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(
                MediaType.APPLICATION_JSON
            ))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].id").isNumber());
    }

    @Test
    void deveCadastrarAutor() throws Exception {

        String nome = nomeUnico();

        long id = criarAutor(nome);

        mockMvc.perform(get("/autores/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.nome").value(nome))
            .andExpect(jsonPath("$.anoNascimento").value(1985));
    }

    @Test
    void deveConsultarAutorPorId() throws Exception {

        String nome = nomeUnico();

        long id = criarAutor(nome);

        mockMvc.perform(get("/autores/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.nome").value(nome));
    }

    @Test
    void deveAtualizarAutor() throws Exception {

        long id = criarAutor(nomeUnico());

        String nomeAtualizado = nomeUnico();

        mockMvc.perform(
                put("/autores/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(autorJson(nomeAtualizado, 1990))
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.nome").value(nomeAtualizado))
            .andExpect(jsonPath("$.anoNascimento").value(1990));

        mockMvc.perform(get("/autores/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value(nomeAtualizado))
            .andExpect(jsonPath("$.anoNascimento").value(1990));
    }

    @Test
    void deveExcluirAutor() throws Exception {

        long id = criarAutor(nomeUnico());

        mockMvc.perform(delete("/autores/{id}", id))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

        mockMvc.perform(get("/autores/{id}", id))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.path").value("/autores/" + id));
    }
}