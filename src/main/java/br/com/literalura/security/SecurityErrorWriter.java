package br.com.literalura.security;

import java.io.IOException;
import java.time.LocalDateTime;

import jakarta.servlet.http.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.literalura.exception.ErrorResponse;

import org.springframework.stereotype.Component;

@Component
public class SecurityErrorWriter {

    private final ObjectMapper mapper;

    public SecurityErrorWriter(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public void write(
        HttpServletRequest request,
        HttpServletResponse response,
        int status
    ) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        if (status == 401) {
            response.setHeader("WWW-Authenticate", "Bearer");
        }

        String error = status == 401
            ? "Nao autorizado"
            : "Acesso proibido";

        String message = status == 401
            ? "Autenticacao obrigatoria ou invalida"
            : "Permissao insuficiente";

        mapper.writeValue(
            response.getOutputStream(),
            new ErrorResponse(
                LocalDateTime.now(),
                status,
                error,
                message,
                request.getRequestURI(),
                null
            )
        );
    }
}