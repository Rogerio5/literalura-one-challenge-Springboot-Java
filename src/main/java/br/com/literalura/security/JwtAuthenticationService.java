package br.com.literalura.security;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;

@Service
@Profile("security")
public class JwtAuthenticationService {

    private final AuthenticationManager manager;
    private final JwtEncoder encoder;
    private final String issuer;
    private final String audience;
    private final long ttl;

    public JwtAuthenticationService(
        AuthenticationManager manager,
        JwtEncoder encoder,
        @Value("${literalura.security.issuer}") String issuer,
        @Value("${literalura.security.audience}") String audience,
        @Value("${literalura.security.ttl-seconds}") long ttl
    ) {
        if (ttl < 60 || ttl > 3600
                || issuer.isBlank() || audience.isBlank()) {
            throw new IllegalStateException(
                "Invalid JWT configuration"
            );
        }

        this.manager = manager;
        this.encoder = encoder;
        this.issuer = issuer;
        this.audience = audience;
        this.ttl = ttl;
    }

    public TokenResponse authenticate(LoginRequest request) {

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException(
                "Invalid credentials"
            );
        }

        var authentication = manager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.username(),
                request.password()
            )
        );

        List<String> roles = authentication.getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .filter(role -> role.equals("ROLE_ADMIN")
                || role.equals("ROLE_USER"))
            .toList();

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(issuer)
            .subject(authentication.getName())
            .audience(List.of(audience))
            .issuedAt(now)
            .notBefore(now)
            .expiresAt(now.plusSeconds(ttl))
            .id(UUID.randomUUID().toString())
            .claim("roles", roles)
            .build();

        JwsHeader header =
            JwsHeader.with(MacAlgorithm.HS256).build();

        String token = encoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        return new TokenResponse(token, "Bearer", ttl);
    }
}