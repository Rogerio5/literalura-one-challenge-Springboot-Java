package br.com.literalura.config;

import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class OpenApiErrorExamplesConfig {

    @Bean
    public OpenApiCustomizer enterpriseErrorExamples() {

        return openApi -> {

            if (openApi.getComponents() != null
                    && openApi.getComponents().getSchemas() != null) {

                Schema<?> schema = openApi.getComponents()
                        .getSchemas().get("ErrorResponse");

                if (schema != null) {

                    schema.setDescription(
                            "Contrato padronizado de erros da API."
                    );

                    describe(schema, "timestamp",
                            "Data e hora da ocorrencia.");

                    describe(schema, "status",
                            "Codigo de status HTTP.");

                    describe(schema, "error",
                            "Categoria do erro.");

                    describe(schema, "message",
                            "Mensagem segura sobre o erro.");

                    describe(schema, "path",
                            "Caminho da requisicao.");

                    describe(schema, "fieldErrors",
                            "Erros de validacao por campo.");
                }
            }

            if (openApi.getPaths() == null) {
                return;
            }

            openApi.getPaths().forEach((path, item) -> {

                item.readOperations().forEach(operation -> {

                    if (operation.getResponses() == null) {
                        return;
                    }

                    operation.getResponses().forEach((code, response) -> {

                        String message = switch (code) {

                            case "400" -> "Dados ou parametros invalidos";
                            case "404" -> "Recurso nao encontrado";
                            case "409" -> "Conflito de integridade";
                            case "415" -> "Formato de conteudo nao suportado";
                            case "500" -> "Erro interno do servidor";

                            default -> null;
                        };

                        if (message == null
                                || response.getContent() == null) {
                            return;
                        }

                        var media = response.getContent()
                                .get("application/json");

                        if (media == null) {
                            return;
                        }

                        Map<String, Object> payload =
                                new LinkedHashMap<>();

                        payload.put("timestamp",
                                "2026-12-07T12:40:00");

                        payload.put("status",
                                Integer.parseInt(code));

                        payload.put("error", message);

                        payload.put("message", message);

                        payload.put("path",
                                path.replace("{id}", "999"));

                        media.addExamples(
                                "http" + code,
                                new Example()
                                        .summary("Exemplo HTTP " + code)
                                        .value(payload)
                        );
                    });
                });
            });
        };
    }

    private void describe(
            Schema<?> schema,
            String field,
            String description) {

        if (schema.getProperties() == null) {
            return;
        }

        Schema<?> property = schema.getProperties().get(field);

        if (property != null) {
            property.setDescription(description);
        }
    }
}