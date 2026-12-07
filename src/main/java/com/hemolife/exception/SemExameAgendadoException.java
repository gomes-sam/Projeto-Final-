package com.hemolife.exception;

public class SemExameAgendadoException extends NegocioException {
    public SemExameAgendadoException() {
        super("Nenhum exame agendado.");
    }
}
