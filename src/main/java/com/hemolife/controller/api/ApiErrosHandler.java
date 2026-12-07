package com.hemolife.controller.api;

import com.hemolife.controller.StatusHttpNegocio;
import com.hemolife.dto.MensagemResponse;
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

@RestControllerAdvice(basePackageClasses = ApiErrosHandler.class)
public class ApiErrosHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiErrosHandler.class);

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<MensagemResponse> negocio(NegocioException exception) {
        return ResponseEntity.status(StatusHttpNegocio.de(exception)).body(new MensagemResponse(exception.getMessage()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            IllegalArgumentException.class})
    public ResponseEntity<MensagemResponse> dadosInvalidos(Exception exception) {
        return ResponseEntity.badRequest().body(new MensagemResponse("Dados invalidos na requisicao."));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<MensagemResponse> tipoNaoSuportado(HttpMediaTypeNotSupportedException exception) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(new MensagemResponse("Envie os dados em JSON."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<MensagemResponse> conflito(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new MensagemResponse("A operacao conflita com dados ja cadastrados."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MensagemResponse> erroInesperado(Exception exception) {
        if (exception instanceof ErrorResponse erroHttp) {
            return ResponseEntity.status(erroHttp.getStatusCode())
                    .body(new MensagemResponse("Requisicao nao suportada."));
        }
        log.error("Erro inesperado na API administrativa", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new MensagemResponse("Erro interno no servidor."));
    }
}
