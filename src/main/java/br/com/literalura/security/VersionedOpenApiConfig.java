package br.com.literalura.security;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class VersionedOpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenApiCustomizer legacyDocumentPaths() {

        return openApi -> {

            if (openApi.getPaths() != null) {

                openApi.getPaths().keySet().removeIf(
                    path -> path.startsWith("/api/v1/")
                );
            }
        };
    }

    @Bean
    public GroupedOpenApi literaluraVersionOne() {

        return GroupedOpenApi.builder()
            .group("v1")
            .pathsToMatch("/api/v1/**")
            .addOpenApiCustomizer(openApi -> {

                openApi.setInfo(
                    new Info()
                        .title("LiterAlura API v1")
                        .version("3.2.0")
                        .description(
                            "API REST versionada com autenticacao JWT "
                            + "e controle de acesso USER e ADMIN."
                        )
                );

                if (openApi.getComponents() == null) {
                    openApi.setComponents(new Components());
                }

                openApi.getComponents().addSecuritySchemes(
                    BEARER_SCHEME,
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                );

                openApi.setSecurity(new ArrayList<>());

                if (openApi.getPaths() == null) {
                    return;
                }

                openApi.getPaths().forEach((path, item) -> {

                    item.readOperations().forEach(operation -> {

                        if ("/api/v1/auth/login".equals(path)) {

                            operation.setSecurity(
                                new ArrayList<>()
                            );

                        } else {

                            operation.setSecurity(
                                List.of(
                                    new SecurityRequirement()
                                        .addList(BEARER_SCHEME)
                                )
                            );
                        }
                    });
                });
            })
            .build();
    }
}