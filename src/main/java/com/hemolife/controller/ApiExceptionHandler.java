package com.hemolife.controller;

import com.hemolife.dto.api.ApiResposta;
import com.hemolife.exception.NegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = {UsuarioController.class, DoadorController.class, OngController.class,
        AdminOngController.class})
public class ApiExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ApiResposta> negocio(NegocioException exception) {
        return ResponseEntity.status(StatusHttpNegocio.de(exception)).body(ApiResposta.erro(exception.getMessage()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            IllegalArgumentException.class})
    public ResponseEntity<ApiResposta> dadosInvalidos(Exception exception) {
        return ResponseEntity.badRequest().body(ApiResposta.erro("Dados invalidos na requisicao."));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResposta> tipoNaoSuportado(HttpMediaTypeNotSupportedException exception) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(ApiResposta.erro("Envie os dados em JSON."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResposta> conflito(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResposta.erro("A operacao conflita com dados ja cadastrados."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResposta> erroInesperado(Exception exception) {
        if (exception instanceof ErrorResponse erroHttp) {
            return ResponseEntity.status(erroHttp.getStatusCode())
                    .body(ApiResposta.erro("Requisicao nao suportada."));
        }
        log.error("Erro inesperado na API", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResposta.erro("Erro interno no servidor."));
    }
}
