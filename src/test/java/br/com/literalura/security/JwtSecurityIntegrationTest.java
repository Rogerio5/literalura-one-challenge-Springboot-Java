package br.com.literalura.security;

import java.time.Instant;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:literalura_security",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "literalura.kafka.enabled=false",
    "spring.kafka.listener.auto-startup=false",
    "spring.kafka.bootstrap-servers=127.0.0.1:1"
})
@AutoConfigureMockMvc
@ActiveProfiles({"test", "security"})
class JwtSecurityIntegrationTest {

    private static final String ADMIN = "synthetic-admin";
    private static final String USER = "synthetic-user";

    private static final String ADMIN_PASSWORD =
        UUID.randomUUID().toString();

    private static final String USER_PASSWORD =
        UUID.randomUUID().toString();

    private static final String ISSUER =
        "https://literalura.local";

    private static final String AUDIENCE =
        "literalura-test";

    private static final BCryptPasswordEncoder BCRYPT =
        new BCryptPasswordEncoder(12);

    private static final String ADMIN_HASH =
        BCRYPT.encode(ADMIN_PASSWORD);

    private static final String USER_HASH =
        BCRYPT.encode(USER_PASSWORD);

    private static final String SIGNING_KEY =
        createSigningKey();

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper mapper;

    @Autowired
    JwtEncoder encoder;

    @Autowired
    JwtDecoder decoder;

    private static String createSigningKey() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);

        return Base64.getEncoder().encodeToString(bytes);
    }

    @DynamicPropertySource
    static void securityProperties(
        DynamicPropertyRegistry registry
    ) {
        registry.add(
            "literalura.security.admin-username", () -> ADMIN
        );

        registry.add(
            "literalura.security.admin-password-hash",
            () -> ADMIN_HASH
        );

        registry.add(
            "literalura.security.user-username", () -> USER
        );

        registry.add(
            "literalura.security.user-password-hash",
            () -> USER_HASH
        );

        registry.add(
            "literalura.security.jwt-secret", () -> SIGNING_KEY
        );

        registry.add(
            "literalura.security.issuer", () -> ISSUER
        );

        registry.add(
            "literalura.security.audience", () -> AUDIENCE
        );

        registry.add(
            "literalura.security.ttl-seconds", () -> 900
        );
    }

    private String login(
        String username,
        String password
    ) throws Exception {

        String body = mapper.writeValueAsString(
            new LoginRequest(username, password)
        );

        String response = mvc.perform(
                post("/api/v1/auth/login")
                    .contentType("application/json")
                    .content(body)
            )
            .andExpect(status().isOk())
            .andExpect(header().string(
                "Cache-Control", "no-store"
            ))
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.expiresIn").value(900))
            .andReturn()
            .getResponse()
            .getContentAsString();

        return mapper.readTree(response)
            .get("accessToken").asText();
    }

    private String signedToken(
        String issuer,
        String audience,
        Instant issuedAt,
        Instant expiresAt
    ) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(issuer)
            .subject(USER)
            .audience(List.of(audience))
            .issuedAt(issuedAt)
            .notBefore(issuedAt)
            .expiresAt(expiresAt)
            .id(UUID.randomUUID().toString())
            .claim("roles", List.of("ROLE_USER"))
            .build();

        return encoder.encode(
            JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims
            )
        ).getTokenValue();
    }

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/actuator/health"))
            .andExpect(status().isOk());
    }

    @Test
    void missingTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/livros"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void userLoginReturnsValidJwt() throws Exception {
        Jwt jwt = decoder.decode(
            login(USER, USER_PASSWORD)
        );

        assertEquals(USER, jwt.getSubject());
        assertTrue(jwt.getAudience().contains(AUDIENCE));
        assertTrue(
            jwt.getClaimAsStringList("roles")
                .contains("ROLE_USER")
        );
    }

    @Test
    void adminLoginReturnsAdminRole() throws Exception {
        Jwt jwt = decoder.decode(
            login(ADMIN, ADMIN_PASSWORD)
        );

        assertTrue(
            jwt.getClaimAsStringList("roles")
                .contains("ROLE_ADMIN")
        );
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(
            post("/api/v1/auth/login")
                .contentType("application/json")
                .content(mapper.writeValueAsString(
                    new LoginRequest(USER, "wrong-password")
                ))
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void unknownUserIsRejected() throws Exception {
        mvc.perform(
            post("/api/v1/auth/login")
                .contentType("application/json")
                .content(mapper.writeValueAsString(
                    new LoginRequest("unknown", "wrong-password")
                ))
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void emptyCredentialsAreRejected() throws Exception {
        mvc.perform(
            post("/api/v1/auth/login")
                .contentType("application/json")
                .content("""
                    {"username":"","password":""}
                    """)
        ).andExpect(status().isBadRequest());
    }

    @Test
    void userCanReadBooks() throws Exception {
        mvc.perform(
            get("/livros")
                .header("Authorization",
                    "Bearer " + login(USER, USER_PASSWORD))
        ).andExpect(status().isOk());
    }

    @Test
    void userCanReadAuthors() throws Exception {
        mvc.perform(
            get("/autores")
                .header("Authorization",
                    "Bearer " + login(USER, USER_PASSWORD))
        ).andExpect(status().isOk());
    }

    @Test
    void userCannotCreateBooks() throws Exception {
        mvc.perform(
            post("/livros")
                .header("Authorization",
                    "Bearer " + login(USER, USER_PASSWORD))
                .contentType("application/json")
                .content("{}")
        )
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void userCannotDeleteAuthors() throws Exception {
        mvc.perform(
            delete("/autores/1")
                .header("Authorization",
                    "Bearer " + login(USER, USER_PASSWORD))
        ).andExpect(status().isForbidden());
    }

    @Test
    void adminReachesBookValidation() throws Exception {
        mvc.perform(
            post("/livros")
                .header("Authorization",
                    "Bearer " + login(ADMIN, ADMIN_PASSWORD))
                .contentType("application/json")
                .content("{}")
        ).andExpect(status().isBadRequest());
    }

    @Test
    void userCannotAccessMonitoring() throws Exception {
        mvc.perform(
            get("/monitoramento/kafka")
                .header("Authorization",
                    "Bearer " + login(USER, USER_PASSWORD))
        ).andExpect(status().isForbidden());
    }

    @Test
    void malformedTokenIsRejected() throws Exception {
        mvc.perform(
            get("/livros")
                .header("Authorization", "Bearer invalid.jwt.token")
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void tamperedSignatureIsRejected() throws Exception {
        String token = login(USER, USER_PASSWORD);

        String[] parts = token.split("\\.");

        char first = parts[2].charAt(0);
        char replacement = first == 'A' ? 'B' : 'A';

        parts[2] = replacement + parts[2].substring(1);

        String tampered = String.join(".", parts);

        mvc.perform(
            get("/livros")
                .header("Authorization", "Bearer " + tampered)
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        Instant now = Instant.now();

        String token = signedToken(
            ISSUER,
            AUDIENCE,
            now.minusSeconds(3600),
            now.minusSeconds(600)
        );

        mvc.perform(
            get("/livros")
                .header("Authorization", "Bearer " + token)
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongIssuerIsRejected() throws Exception {
        Instant now = Instant.now();

        String token = signedToken(
            "https://invalid.local",
            AUDIENCE,
            now,
            now.plusSeconds(900)
        );

        mvc.perform(
            get("/livros")
                .header("Authorization", "Bearer " + token)
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongAudienceIsRejected() throws Exception {
        Instant now = Instant.now();

        String token = signedToken(
            ISSUER,
            "invalid-audience",
            now,
            now.plusSeconds(900)
        );

        mvc.perform(
            get("/livros")
                .header("Authorization", "Bearer " + token)
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void futureTokenIsRejected() throws Exception {
        Instant now = Instant.now();

        String token = signedToken(
            ISSUER,
            AUDIENCE,
            now.plusSeconds(600),
            now.plusSeconds(1500)
        );

        mvc.perform(
            get("/livros")
                .header("Authorization", "Bearer " + token)
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void unknownRouteIsDenied() throws Exception {
        mvc.perform(
            get("/restricted-unknown-route")
                .header("Authorization",
                    "Bearer " + login(USER, USER_PASSWORD))
        ).andExpect(status().isForbidden());
    }


    // V32_VERSIONED_API_CONTRACT

    @org.junit.jupiter.api.Test
    void versionedBooksRequireAuthentication() throws Exception {
        mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/api/v1/livros")
        ).andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .status().isUnauthorized()
        );
    }

    @org.junit.jupiter.api.Test
    void versionedAuthorsRequireAuthentication() throws Exception {
        mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/api/v1/autores")
        ).andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .status().isUnauthorized()
        );
    }

    @org.junit.jupiter.api.Test
    void versionedBooksAllowUser() throws Exception {
        mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/api/v1/livros")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.jwt()
                        .authorities(
                            new org.springframework.security.core.authority
                                .SimpleGrantedAuthority("ROLE_USER")
                        )
                )
        ).andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .status().isOk()
        );
    }

    @org.junit.jupiter.api.Test
    void versionedAuthorsAllowUser() throws Exception {
        mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/api/v1/autores")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.jwt()
                        .authorities(
                            new org.springframework.security.core.authority
                                .SimpleGrantedAuthority("ROLE_USER")
                        )
                )
        ).andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .status().isOk()
        );
    }

    @org.junit.jupiter.api.Test
    void versionedBookWriteRejectsUser() throws Exception {
        mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .post("/api/v1/livros")
                .contentType("application/json")
                .content("{}")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.jwt()
                        .authorities(
                            new org.springframework.security.core.authority
                                .SimpleGrantedAuthority("ROLE_USER")
                        )
                )
        ).andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .status().isForbidden()
        );
    }

    @org.junit.jupiter.api.Test
    void versionedAuthorDeleteRejectsUser() throws Exception {
        mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .delete("/api/v1/autores/1")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.jwt()
                        .authorities(
                            new org.springframework.security.core.authority
                                .SimpleGrantedAuthority("ROLE_USER")
                        )
                )
        ).andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .status().isForbidden()
        );
    }

    @org.junit.jupiter.api.Test
    void versionedBookWriteAllowsAdminValidation() throws Exception {
        mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .post("/api/v1/livros")
                .contentType("application/json")
                .content("{}")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.jwt()
                        .authorities(
                            new org.springframework.security.core.authority
                                .SimpleGrantedAuthority("ROLE_ADMIN")
                        )
                )
        ).andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .status().isBadRequest()
        );
    }

    @org.junit.jupiter.api.Test
    void versionedOpenApiRejectsAnonymous() throws Exception {
        mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/v3/api-docs/v1")
        ).andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .status().isUnauthorized()
        );
    }

    @org.junit.jupiter.api.Test
    void versionedOpenApiRejectsUser() throws Exception {
        mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/v3/api-docs/v1")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.jwt()
                        .authorities(
                            new org.springframework.security.core.authority
                                .SimpleGrantedAuthority("ROLE_USER")
                        )
                )
        ).andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .status().isForbidden()
        );
    }

    @org.junit.jupiter.api.Test
    void versionedOpenApiAllowsAdminAndDocumentsJwt() throws Exception {
        mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/v3/api-docs/v1")
                .with(
                    org.springframework.security.test.web.servlet.request
                        .SecurityMockMvcRequestPostProcessors.jwt()
                        .authorities(
                            new org.springframework.security.core.authority
                                .SimpleGrantedAuthority("ROLE_ADMIN")
                        )
                )
        )
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .status().isOk()
        )
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.info.version").value("3.2.0")
        )
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.components.securitySchemes.bearerAuth.scheme")
                .value("bearer")
        )
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.paths['/api/v1/livros'].get").exists()
        )
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.paths['/api/v1/autores'].get").exists()
        )
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.paths['/api/v1/auth/login'].post").exists()
        )
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.paths['/api/v1/livros'].get.security[0].bearerAuth")
                .exists()
        );
    }



    // V32_SWAGGER_BROWSER_CONTRACT

    @org.junit.jupiter.api.Test
    void swaggerConsolePageIsPublic() throws Exception {

        mvc.perform(
            org.springframework.test.web.servlet.request
                .MockMvcRequestBuilders.get("/docs-console.html")
        ).andExpect(
            org.springframework.test.web.servlet.result
                .MockMvcResultMatchers.status().isOk()
        ).andExpect(
            org.springframework.test.web.servlet.result
                .MockMvcResultMatchers.content().string(
                    org.hamcrest.Matchers.containsString(
                        "API Developer Console"
                    )
                )
        );
    }

    @org.junit.jupiter.api.Test
    void swaggerConsoleScriptIsPublic() throws Exception {

        mvc.perform(
            org.springframework.test.web.servlet.request
                .MockMvcRequestBuilders.get("/docs-console.js")
        ).andExpect(
            org.springframework.test.web.servlet.result
                .MockMvcResultMatchers.status().isOk()
        ).andExpect(
            org.springframework.test.web.servlet.result
                .MockMvcResultMatchers.content().string(
                    org.hamcrest.Matchers.containsString(
                        "/v3/api-docs/v1"
                    )
                )
        );
    }

    @org.junit.jupiter.api.Test
    void swaggerConsoleStyleIsPublic() throws Exception {

        mvc.perform(
            org.springframework.test.web.servlet.request
                .MockMvcRequestBuilders.get("/docs-console.css")
        ).andExpect(
            org.springframework.test.web.servlet.result
                .MockMvcResultMatchers.status().isOk()
        );
    }

    @org.junit.jupiter.api.Test
    void swaggerBrowserAssetsArePublic() throws Exception {

        mvc.perform(
            org.springframework.test.web.servlet.request
                .MockMvcRequestBuilders.get(
                    "/swagger-ui/swagger-ui-bundle.js"
                )
        ).andExpect(
            org.springframework.test.web.servlet.result
                .MockMvcResultMatchers.status().isOk()
        );

        mvc.perform(
            org.springframework.test.web.servlet.request
                .MockMvcRequestBuilders.get(
                    "/swagger-ui/swagger-ui.css"
                )
        ).andExpect(
            org.springframework.test.web.servlet.result
                .MockMvcResultMatchers.status().isOk()
        );
    }

}
