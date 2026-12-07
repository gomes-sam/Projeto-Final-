package com.hemolife.exception;

public class CredenciaisInvalidasException extends NegocioException {
    public CredenciaisInvalidasException() {
        super("Email ou senha invalidos.");
    }

    public CredenciaisInvalidasException(String mensagem) {
        super(mensagem);
    }
}
