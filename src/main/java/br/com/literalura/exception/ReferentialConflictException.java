package br.com.literalura.exception;

public class ReferentialConflictException extends RuntimeException {

    public ReferentialConflictException(String message) {
        super(message);
    }
}