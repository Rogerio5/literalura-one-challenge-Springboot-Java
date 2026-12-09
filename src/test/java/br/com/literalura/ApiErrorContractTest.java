package br.com.literalura;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@org.springframework.context.annotation.Import(br.com.literalura.security.LegacyRegressionSecurity.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiErrorContractTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void livroIdInvalidoRetorna400() throws Exception {

        mvc.perform(get("/livros/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/livros/abc"))
                .andExpect(jsonPath("$.message").value(
                        "O parametro informado possui formato invalido"));
    }

    @Test
    void autorIdInvalidoRetorna400() throws Exception {

        mvc.perform(get("/autores/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/autores/abc"));
    }

    @Test
    void livroInexistenteRetorna404() throws Exception {

        String path = "/livros/" + Long.MAX_VALUE;

        mvc.perform(get(path))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value(path))
                .andExpect(jsonPath("$.message").value(
                        "Livro nao encontrado"));
    }

    @Test
    void autorInexistenteRetorna404() throws Exception {

        String path = "/autores/" + Long.MAX_VALUE;

        mvc.perform(get(path))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value(path))
                .andExpect(jsonPath("$.message").value(
                        "Autor nao encontrado"));
    }

    @Test
    void rotaInexistenteRetorna404() throws Exception {

        String path = "/api/rota-inexistente-teste";

        mvc.perform(get(path))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value(path));
    }

    @Test
    void metodoNaoPermitidoRetorna405() throws Exception {

        mvc.perform(patch("/livros"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.path").value("/livros"));
    }

    @Test
    void formatoIncompativelRetorna415() throws Exception {

        mvc.perform(post("/livros")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("conteudo invalido"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.path").value("/livros"));
    }

    @Test
    void jsonMalformadoRetorna400() throws Exception {

        mvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/livros"));
    }

    @Test
    void camposObrigatoriosAusentesRetornam400() throws Exception {

        mvc.perform(post("/autores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/autores"))
                .andExpect(jsonPath("$.fieldErrors.nome").exists())
                .andExpect(jsonPath("$.fieldErrors.anoNascimento").exists());
    }
}