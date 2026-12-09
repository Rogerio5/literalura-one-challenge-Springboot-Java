package br.com.literalura.security;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;

import br.com.literalura.exception.ErrorResponse;

import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("security")
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final JwtAuthenticationService service;

    public AuthController(JwtAuthenticationService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
        @Valid @RequestBody LoginRequest request,
        HttpServletRequest httpRequest
    ) {
        try {
            return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(service.authenticate(request));

        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401)
                .cacheControl(CacheControl.noStore())
                .body(new ErrorResponse(
                    LocalDateTime.now(),
                    401,
                    "Nao autorizado",
                    "Credenciais invalidas",
                    httpRequest.getRequestURI(),
                    null
                ));
        }
    }
}