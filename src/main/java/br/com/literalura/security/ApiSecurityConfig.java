package br.com.literalura.security;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@Profile("security")
public class ApiSecurityConfig {

    @Bean
    SecurityFilterChain apiSecurity(
        HttpSecurity http,
        SecurityErrorWriter errors
    ) throws Exception {

        JwtGrantedAuthoritiesConverter authorities =
            new JwtGrantedAuthoritiesConverter();

        authorities.setAuthoritiesClaimName("roles");
        authorities.setAuthorityPrefix("");

        JwtAuthenticationConverter converter =
            new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(authorities);

        http
            .csrf(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable)
            .requestCache(AbstractHttpConfigurer::disable)
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )
            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    org.springframework.http.HttpMethod.GET,
                    "/docs-console.html",
                    "/docs-console.js",
                    "/docs-console.css",
                    "/swagger-ui/swagger-ui.css",
                    "/swagger-ui/swagger-ui-bundle.js"
                ).permitAll()
.requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/auth/login"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/actuator/health"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/actuator/prometheus",
                    "/monitoramento/kafka",
                    "/api/v1/monitoramento/kafka"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.GET,
                    "/livros", "/livros/**",
                    "/autores", "/autores/**",
                    "/api/v1/livros", "/api/v1/livros/**",
                    "/api/v1/autores", "/api/v1/autores/**"
                ).hasAnyRole("USER", "ADMIN")

                .requestMatchers(
                    HttpMethod.POST,
                    "/livros", "/autores",
                    "/api/v1/livros",
                    "/api/v1/autores"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/livros/**", "/autores/**",
                    "/api/v1/livros/**",
                    "/api/v1/autores/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/livros/**", "/autores/**",
                    "/api/v1/livros/**",
                    "/api/v1/autores/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs",
                    "/v3/api-docs/**"
                ).hasRole("ADMIN")

                .anyRequest().denyAll()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(
                    (req, res, err) ->
                        errors.write(req, res, 401)
                )
                .accessDeniedHandler(
                    (req, res, err) ->
                        errors.write(req, res, 403)
                )
            )
            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt ->
                    jwt.jwtAuthenticationConverter(converter)
                )
                .authenticationEntryPoint(
                    (req, res, err) ->
                        errors.write(req, res, 401)
                )
                .accessDeniedHandler(
                    (req, res, err) ->
                        errors.write(req, res, 403)
                )
            );

        return http.build();
    }
}
