package com.hemolife.controller.api;

import com.hemolife.dto.MensagemResponse;
import com.hemolife.dto.RespostaOperacao;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

final class RespostasApi {
    private RespostasApi() {
    }

    static ResponseEntity<?> criado(RespostaOperacao<?> resposta) {
        return responder(resposta, HttpStatus.CREATED);
    }

    static ResponseEntity<?> ok(RespostaOperacao<?> resposta) {
        return responder(resposta, HttpStatus.OK);
    }

    private static ResponseEntity<?> responder(RespostaOperacao<?> resposta, HttpStatus statusSucesso) {
        if (resposta.sucesso()) {
            return ResponseEntity.status(statusSucesso).body(resposta.dados());
        }
        return ResponseEntity.badRequest().body(new MensagemResponse(resposta.mensagem()));
    }
}
