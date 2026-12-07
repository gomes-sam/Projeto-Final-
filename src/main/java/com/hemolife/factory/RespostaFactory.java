package com.hemolife.factory;

import com.hemolife.dto.RespostaOperacao;

public abstract class RespostaFactory {

    public <T> RespostaOperacao<T> responder(String texto) {
        return responder(texto, null);
    }

    public <T> RespostaOperacao<T> responder(String texto, T dados) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O texto da resposta deve ser informado.");
        }
        return criarResposta(texto.trim(), dados);
    }

    protected abstract <T> RespostaOperacao<T> criarResposta(String texto, T dados);
}
