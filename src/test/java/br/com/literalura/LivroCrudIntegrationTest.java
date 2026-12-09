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
    "spring.datasource.url=jdbc:h2:mem:literalura_livro_crud",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.kafka.bootstrap-servers=127.0.0.1:1",
    "spring.kafka.listener.auto-startup=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LivroCrudIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String tituloUnico() {
        return "Livro Teste " + UUID.randomUUID();
    }

    private long extrairId(MvcResult result) throws Exception {

        long id = objectMapper.readTree(
            result.getResponse().getContentAsString()
        ).path("id").asLong();

        assertTrue(id > 0);

        return id;
    }

    private long criarAutor() throws Exception {

        String json = objectMapper.writeValueAsString(
            Map.of(
                "nome", "Autor Teste " + UUID.randomUUID(),
                "anoNascimento", 1985
            )
        );

        MvcResult result = mockMvc.perform(
                post("/autores")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json)
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andReturn();

        return extrairId(result);
    }

    private String livroJson(
            String titulo,
            int anoPublicacao,
            long autorId) throws Exception {

        return objectMapper.writeValueAsString(
            Map.of(
                "titulo", titulo,
                "anoPublicacao", anoPublicacao,
                "autor", Map.of("id", autorId)
            )
        );
    }

    private long criarLivro(String titulo, long autorId)
            throws Exception {

        MvcResult result = mockMvc.perform(
                post("/livros")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(livroJson(titulo, 2020, autorId))
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.titulo").value(titulo))
            .andExpect(jsonPath("$.anoPublicacao").value(2020))
            .andReturn();

        return extrairId(result);
    }

    @Test
    void deveListarLivros() throws Exception {

        long autorId = criarAutor();
        String titulo = tituloUnico();

        long id = criarLivro(titulo, autorId);

        mockMvc.perform(get("/livros"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(
                MediaType.APPLICATION_JSON
            ))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath(
                "$[?(@.id == " + id + ")]"
            ).isNotEmpty());
    }

    @Test
    void deveCadastrarLivro() throws Exception {

        long autorId = criarAutor();
        String titulo = tituloUnico();

        long id = criarLivro(titulo, autorId);

        mockMvc.perform(get("/livros/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.titulo").value(titulo))
            .andExpect(jsonPath("$.anoPublicacao").value(2020));
    }

    @Test
    void deveConsultarLivroPorId() throws Exception {

        long autorId = criarAutor();
        String titulo = tituloUnico();

        long id = criarLivro(titulo, autorId);

        mockMvc.perform(get("/livros/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.titulo").value(titulo))
            .andExpect(jsonPath("$.autor.id").value(autorId));
    }

    @Test
    void deveAtualizarLivro() throws Exception {

        long autorId = criarAutor();

        long id = criarLivro(tituloUnico(), autorId);

        String novoTitulo = tituloUnico();

        mockMvc.perform(
                put("/livros/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(livroJson(novoTitulo, 2022, autorId))
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.titulo").value(novoTitulo))
            .andExpect(jsonPath("$.anoPublicacao").value(2022));

        mockMvc.perform(get("/livros/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value(novoTitulo))
            .andExpect(jsonPath("$.anoPublicacao").value(2022));
    }

    @Test
    void deveExcluirLivro() throws Exception {

        long autorId = criarAutor();

        long id = criarLivro(tituloUnico(), autorId);

        mockMvc.perform(delete("/livros/{id}", id))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

        mockMvc.perform(get("/livros/{id}", id))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.path").value("/livros/" + id));

        mockMvc.perform(get("/autores/{id}", autorId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(autorId));
    }
}