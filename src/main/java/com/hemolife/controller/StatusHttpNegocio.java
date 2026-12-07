package com.hemolife.controller;

import com.hemolife.exception.CadastroAdminNegadoException;
import com.hemolife.exception.CnpjJaCadastradoException;
import com.hemolife.exception.ConflitoAgendamentoException;
import com.hemolife.exception.CredenciaisInvalidasException;
import com.hemolife.exception.EmailJaCadastradoException;
import com.hemolife.exception.ExameNaoEncontradoException;
import com.hemolife.exception.InscricaoDuplicadaException;
import com.hemolife.exception.InscricaoNaoEncontradaException;
import com.hemolife.exception.NegocioException;
import com.hemolife.exception.OngEmUsoException;
import com.hemolife.exception.OngNaoEncontradaException;
import com.hemolife.exception.UnidadeNaoEncontradaException;
import com.hemolife.exception.UsuarioNaoEncontradoException;
import org.springframework.http.HttpStatus;

public final class StatusHttpNegocio {
    private StatusHttpNegocio() {
    }

    public static HttpStatus de(NegocioException exception) {
        return switch (exception) {
            case CredenciaisInvalidasException e -> HttpStatus.UNAUTHORIZED;
            case CadastroAdminNegadoException e -> HttpStatus.FORBIDDEN;
            case UsuarioNaoEncontradoException e -> HttpStatus.NOT_FOUND;
            case OngNaoEncontradaException e -> HttpStatus.NOT_FOUND;
            case UnidadeNaoEncontradaException e -> HttpStatus.NOT_FOUND;
            case ExameNaoEncontradoException e -> HttpStatus.NOT_FOUND;
            case InscricaoNaoEncontradaException e -> HttpStatus.NOT_FOUND;
            case EmailJaCadastradoException e -> HttpStatus.CONFLICT;
            case CnpjJaCadastradoException e -> HttpStatus.CONFLICT;
            case InscricaoDuplicadaException e -> HttpStatus.CONFLICT;
            case ConflitoAgendamentoException e -> HttpStatus.CONFLICT;
            case OngEmUsoException e -> HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
    }
}
