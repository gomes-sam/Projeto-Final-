package com.hemolife.exception;

public class SemOperacaoParaDesfazerException extends NegocioException {
    public SemOperacaoParaDesfazerException() {
        super("Nenhuma operacao para desfazer.");
    }
}
