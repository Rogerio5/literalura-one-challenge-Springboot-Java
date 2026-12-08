package br.com.literalura.config;

import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiDocumentationConfig {

    @Bean
    public OpenApiCustomizer enterpriseApiMetadata() {

        return openApi -> openApi.info(
                new Info()
                        .title("LiterAlura Enterprise API")
                        .version("3.1.0")
                        .description(
                                "REST API for book and author management, "
                                + "event-driven integration with Apache Kafka, "
                                + "structured error contracts, "
                                + "data validation and observability."
                        )
                        .contact(
                                new Contact()
                                        .name("Sabino Tech")
                                        .url(
                                                "https://github.com/Rogerio5/"
                                                + "literalura-one-challenge-Springboot-Java"
                                        )
                        )
        );
    }
}