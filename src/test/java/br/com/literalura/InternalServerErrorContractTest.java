package br.com.literalura;

import br.com.literalura.exception.GlobalExceptionHandler;
import br.com.literalura.service.AutorService;
import br.com.literalura.service.LivroService;
import br.com.literalura.repository.LivroRepository;
import br.com.literalura.controller.LivroController;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@org.springframework.context.annotation.Import({br.com.literalura.security.LegacyRegressionSecurity.class, GlobalExceptionHandler.class})
@WebMvcTest(LivroController.class)

@ActiveProfiles("test")
class InternalServerErrorContractTest {

    private static final String PRIVATE_MARKER =
            "SYNTHETIC_PRIVATE_INTERNAL_DETAIL";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private LivroService livroService;

    @MockBean
    private AutorService autorService;

    @MockBean
    private LivroRepository livroRepository;

    private void simulateFailure() {
        when(livroService.listarTodos())
                .thenThrow(new IllegalStateException(
                        PRIVATE_MARKER));
    }

    @Test
    void deveRetornarHttp500Padronizado() throws Exception {

        simulateFailure();

        mvc.perform(get("/livros"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(
                        "application/json"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.path").value("/livros"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.error").isNotEmpty())
                .andExpect(jsonPath("$.message").value(
                        "Nao foi possivel processar a requisicao"));
    }

    @Test
    void naoDeveExporDetalhesInternos() throws Exception {

        simulateFailure();

        mvc.perform(get("/livros"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(
                        not(containsString(PRIVATE_MARKER))))
                .andExpect(content().string(
                        not(containsString("IllegalStateException"))))
                .andExpect(jsonPath("$.trace").doesNotExist())
                .andExpect(jsonPath("$.exception").doesNotExist())
                .andExpect(jsonPath("$.stackTrace").doesNotExist());
    }
}