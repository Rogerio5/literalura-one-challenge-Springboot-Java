package br.com.literalura.security;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Profile("!security")
public class DefaultDenySecurityConfig {

    @Bean
    SecurityFilterChain defaultDenySecurity(
        HttpSecurity http,
        SecurityErrorWriter errors
    ) throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .requestCache(AbstractHttpConfigurer::disable)
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )
            .authorizeHttpRequests(auth ->
                auth.anyRequest().denyAll()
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
            );

        return http.build();
    }
}