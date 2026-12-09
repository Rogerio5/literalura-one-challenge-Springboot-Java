package br.com.literalura.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

@Configuration
@Profile("security")
public class JwtSecurityBeans {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    UserDetailsService userDetailsService(
        @Value("${literalura.security.admin-username}") String admin,
        @Value("${literalura.security.admin-password-hash}") String adminHash,
        @Value("${literalura.security.user-username}") String user,
        @Value("${literalura.security.user-password-hash}") String userHash
    ) {
        String pattern = "\\$2[aby]\\$(1[2-6])\\$[./A-Za-z0-9]{53}";

        if (admin.isBlank() || user.isBlank()
                || admin.equalsIgnoreCase(user)
                || adminHash.equals(userHash)
                || !adminHash.matches(pattern)
                || !userHash.matches(pattern)) {
            throw new IllegalStateException(
                "Invalid security account configuration"
            );
        }

        return new InMemoryUserDetailsManager(
            User.withUsername(admin)
                .password(adminHash)
                .roles("ADMIN").build(),
            User.withUsername(user)
                .password(userHash)
                .roles("USER").build()
        );
    }

    @Bean
    AuthenticationManager authenticationManager(
        UserDetailsService users,
        PasswordEncoder encoder
    ) {
        DaoAuthenticationProvider provider =
            new DaoAuthenticationProvider();

        provider.setUserDetailsService(users);
        provider.setPasswordEncoder(encoder);

        return new ProviderManager(provider);
    }

    @Bean
    SecretKey jwtSigningKey(
        @Value("${literalura.security.jwt-secret}") String secret
    ) {
        byte[] key = Base64.getDecoder().decode(secret);

        if (key.length < 32) {
            throw new IllegalStateException(
                "JWT signing key must contain at least 256 bits"
            );
        }

        return new SecretKeySpec(key, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey key) {
        return new NimbusJwtEncoder(
            new ImmutableSecret<>(key)
        );
    }

    @Bean
    JwtDecoder jwtDecoder(
        SecretKey key,
        @Value("${literalura.security.issuer}") String issuer,
        @Value("${literalura.security.audience}") String audience
    ) {
        NimbusJwtDecoder decoder =
            NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> claims = jwt -> {

            if (jwt.getAudience() == null
                    || !jwt.getAudience().contains(audience)
                    || jwt.getExpiresAt() == null
                    || jwt.getIssuedAt() == null
                    || jwt.getSubject() == null
                    || jwt.getSubject().isBlank()) {

                return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token")
                );
            }

            return OAuth2TokenValidatorResult.success();
        };

        decoder.setJwtValidator(
            new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer),
                claims
            )
        );

        return decoder;
    }
}