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
    "spring.datasource.url=jdbc:h2:mem:literalura_referential",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.kafka.bootstrap-servers=127.0.0.1:1",
    "spring.kafka.listener.auto-startup=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReferentialIntegrityIntegrationTest {

    private static final long MISSING_AUTHOR = Long.MAX_VALUE;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    private String uniqueName() {
        return "Integracao " + UUID.randomUUID();
    }

    private long extractId(MvcResult result) throws Exception {
        long id = mapper.readTree(
            result.getResponse().getContentAsString()
        ).path("id").asLong();

        assertTrue(id > 0);
        return id;
    }

    private long createAuthor() throws Exception {
        return extractId(
            mvc.perform(post("/autores")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of(
                    "nome", uniqueName(),
                    "anoNascimento", 1985
                ))))
                .andExpect(status().isCreated())
                .andReturn()
        );
    }

    private String bookJson(String title, long authorId)
            throws Exception {

        return mapper.writeValueAsString(Map.of(
            "titulo", title,
            "anoPublicacao", 2020,
            "autor", Map.of("id", authorId)
        ));
    }

    private long createBook(String title, long authorId)
            throws Exception {

        return extractId(
            mvc.perform(post("/livros")
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookJson(title, authorId)))
                .andExpect(status().isCreated())
                .andReturn()
        );
    }

    @Test
    void devePermitirLivroComAutorExistente() throws Exception {
        long author = createAuthor();
        long book = createBook(uniqueName(), author);

        mvc.perform(get("/livros/{id}", book))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.autor.id").value(author));
    }

    @Test
    void deveRejeitarLivroSemAutor() throws Exception {
        String title = uniqueName();

        mvc.perform(post("/livros")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(Map.of(
                "titulo", title,
                "anoPublicacao", 2020
            ))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.path").value("/livros"));

        mvc.perform(get("/livros"))
            .andExpect(status().isOk())
            .andExpect(jsonPath(
                "$[?(@.titulo == '" + title + "')]"
            ).isEmpty());
    }

    @Test
    void deveRejeitarLivroComAutorInexistente() throws Exception {
        String title = uniqueName();

        mvc.perform(post("/livros")
            .contentType(MediaType.APPLICATION_JSON)
            .content(bookJson(title, MISSING_AUTHOR)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.path").value("/livros"));

        mvc.perform(get("/livros"))
            .andExpect(status().isOk())
            .andExpect(jsonPath(
                "$[?(@.titulo == '" + title + "')]"
            ).isEmpty());
    }

    @Test
    void deveRejeitarAtualizacaoParaAutorInexistente()
            throws Exception {

        long author = createAuthor();
        String title = uniqueName();
        long book = createBook(title, author);

        mvc.perform(put("/livros/{id}", book)
            .contentType(MediaType.APPLICATION_JSON)
            .content(bookJson(uniqueName(), MISSING_AUTHOR)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.path").value("/livros/" + book));

        mvc.perform(get("/livros/{id}", book))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value(title))
            .andExpect(jsonPath("$.autor.id").value(author));
    }

    @Test
    void deveImpedirExclusaoDeAutorComLivros()
            throws Exception {

        long author = createAuthor();
        long book = createBook(uniqueName(), author);

        mvc.perform(delete("/autores/{id}", author))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.path").value("/autores/" + author));

        mvc.perform(get("/autores/{id}", author))
            .andExpect(status().isOk());

        mvc.perform(get("/livros/{id}", book))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.autor.id").value(author));
    }

    @Test
    void devePermitirAtualizacaoParaOutroAutorValido()
            throws Exception {

        long original = createAuthor();
        long replacement = createAuthor();
        long book = createBook(uniqueName(), original);

        mvc.perform(put("/livros/{id}", book)
            .contentType(MediaType.APPLICATION_JSON)
            .content(bookJson(uniqueName(), replacement)))
            .andExpect(status().isOk());

        mvc.perform(get("/livros/{id}", book))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.autor.id").value(replacement));

        mvc.perform(get("/autores/{id}", original))
            .andExpect(status().isOk());
    }
}