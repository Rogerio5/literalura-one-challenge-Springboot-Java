package br.com.literalura.security;

public record TokenResponse(
    String accessToken,
    String tokenType,
    long expiresIn
) {}