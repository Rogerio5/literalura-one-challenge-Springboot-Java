package br.com.literalura;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@org.springframework.context.annotation.Import(br.com.literalura.security.LegacyRegressionSecurity.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiContractTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    private JsonNode document() throws Exception {

        String body = mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return mapper.readTree(body);
    }

    private JsonNode operation(
            JsonNode doc,
            String path,
            String method) {

        JsonNode operation = doc.path("paths")
                .path(path)
                .path(method);

        assertFalse(
                operation.isMissingNode(),
                method + " " + path
        );

        return operation;
    }

    private void verifyResponses(
            JsonNode operation,
            String... codes) {

        JsonNode responses = operation.path("responses");

        Set<String> actual = new HashSet<>();

        responses.fieldNames().forEachRemaining(actual::add);

        assertEquals(Set.of(codes), actual);
    }

    @Test
    void metadataProfissional() throws Exception {

        JsonNode doc = document();

        assertEquals(
                "LiterAlura Enterprise API",
                doc.path("info").path("title").asText()
        );

        assertEquals(
                "3.1.0",
                doc.path("info").path("version").asText()
        );

        assertFalse(
                doc.path("info")
                        .path("description")
                        .asText()
                        .isBlank()
        );
    }

    @Test
    void possuiOnzeOperacoesRest() throws Exception {

        JsonNode doc = document();

        Set<String> methods = Set.of(
                "get", "post", "put", "delete",
                "patch", "head", "options", "trace"
        );

        int count = 0;

        for (JsonNode path : doc.path("paths")) {

            Iterator<String> names = path.fieldNames();

            while (names.hasNext()) {

                if (methods.contains(names.next())) {
                    count++;
                }
            }
        }

        assertEquals(11, count);
    }

    @Test
    void contratosHttpLivros() throws Exception {

        JsonNode doc = document();

        verifyResponses(
                operation(doc, "/livros", "get"),
                "200", "500"
        );

        verifyResponses(
                operation(doc, "/livros/{id}", "get"),
                "200", "400", "404", "500"
        );

        verifyResponses(
                operation(doc, "/livros", "post"),
                "201", "400", "404", "415", "500"
        );

        verifyResponses(
                operation(doc, "/livros/{id}", "put"),
                "200", "400", "404", "415", "500"
        );

        JsonNode delete =
                operation(doc, "/livros/{id}", "delete");

        verifyResponses(
                delete,
                "204", "400", "404", "500"
        );

        JsonNode content = delete.path("responses")
                .path("204").path("content");

        assertTrue(
                content.isMissingNode() || content.isEmpty()
        );
    }

    @Test
    void contratosHttpAutores() throws Exception {

        JsonNode doc = document();

        verifyResponses(
                operation(doc, "/autores", "get"),
                "200", "500"
        );

        verifyResponses(
                operation(doc, "/autores/{id}", "get"),
                "200", "400", "404", "500"
        );

        verifyResponses(
                operation(doc, "/autores", "post"),
                "201", "400", "415", "500"
        );

        verifyResponses(
                operation(doc, "/autores/{id}", "put"),
                "200", "400", "404", "415", "500"
        );

        JsonNode delete =
                operation(doc, "/autores/{id}", "delete");

        verifyResponses(
                delete,
                "204", "400", "404", "409", "500"
        );

        JsonNode content = delete.path("responses")
                .path("204").path("content");

        assertTrue(
                content.isMissingNode() || content.isEmpty()
        );
    }

    @Test
    void contratoMonitoramentoKafka() throws Exception {

        JsonNode doc = document();

        JsonNode kafka = operation(
                doc,
                "/monitoramento/kafka",
                "get"
        );

        verifyResponses(kafka, "200", "500");

        assertFalse(
                kafka.path("summary").asText().isBlank()
        );
    }

    @Test
    void schemaPadronizadoDeErros() throws Exception {

        JsonNode doc = document();

        JsonNode schema = doc.path("components")
                .path("schemas")
                .path("ErrorResponse");

        assertFalse(schema.isMissingNode());

        assertFalse(
                schema.path("description").asText().isBlank()
        );

        JsonNode properties = schema.path("properties");

        for (String field : Set.of(
                "timestamp",
                "status",
                "error",
                "message",
                "path",
                "fieldErrors")) {

            assertTrue(
                    properties.has(field),
                    "Campo ausente: " + field
            );

            assertFalse(
                    properties.path(field)
                            .path("description")
                            .asText()
                            .isBlank(),
                    "Descricao ausente: " + field
            );
        }
    }

    @Test
    void exemplosJsonDosErros() throws Exception {

        JsonNode doc = document();

        Set<String> expected = Set.of(
                "400", "404", "409", "415", "500"
        );

        Set<String> found = new HashSet<>();

        Iterator<Map.Entry<String, JsonNode>> paths =
                doc.path("paths").fields();

        while (paths.hasNext()) {

            Map.Entry<String, JsonNode> path = paths.next();

            for (JsonNode operation : path.getValue()) {

                Iterator<Map.Entry<String, JsonNode>> responses =
                        operation.path("responses").fields();

                while (responses.hasNext()) {

                    Map.Entry<String, JsonNode> response =
                            responses.next();

                    String code = response.getKey();

                    if (!expected.contains(code)) {
                        continue;
                    }

                    JsonNode media = response.getValue()
                            .path("content")
                            .path("application/json");

                    assertEquals(
                            "#/components/schemas/ErrorResponse",
                            media.path("schema")
                                    .path("$ref").asText()
                    );

                    JsonNode example = media.path("examples")
                            .path("http" + code)
                            .path("value");

                    assertFalse(example.isMissingNode());

                    assertEquals(
                            Integer.parseInt(code),
                            example.path("status").asInt()
                    );

                    assertEquals(
                            path.getKey().replace("{id}", "999"),
                            example.path("path").asText()
                    );

                    for (String field : Set.of(
                            "timestamp", "error", "message")) {

                        assertFalse(
                                example.path(field)
                                        .asText()
                                        .isBlank()
                        );
                    }

                    found.add(code);
                }
            }
        }

        assertEquals(expected, found);
    }

    @Test
    void operacoesOrganizadasPorTags() throws Exception {

        JsonNode doc = document();

        Set<String> tags = new HashSet<>();

        Set<String> methods = Set.of(
                "get", "post", "put", "delete",
                "patch", "head", "options", "trace"
        );

        doc.path("paths").fields().forEachRemaining(path -> {

            String expectedTag;

            if (path.getKey().startsWith("/livros")) {

                expectedTag = "Livros";

            } else if (path.getKey().startsWith("/autores")) {

                expectedTag = "Autores";

            } else {

                expectedTag = "Monitoramento";
            }

            path.getValue().fields().forEachRemaining(entry -> {

                if (!methods.contains(entry.getKey())) {
                    return;
                }

                JsonNode operation = entry.getValue();

                Set<String> operationTags = new HashSet<>();

                operation.path("tags").forEach(tag ->
                        operationTags.add(tag.asText()));

                assertTrue(
                        operationTags.contains(expectedTag),
                        path.getKey() + " " + entry.getKey()
                );

                assertFalse(
                        operation.path("summary")
                                .asText().isBlank()
                );

                tags.add(expectedTag);
            });
        });

        assertEquals(
                Set.of("Livros", "Autores", "Monitoramento"),
                tags
        );
    }
}