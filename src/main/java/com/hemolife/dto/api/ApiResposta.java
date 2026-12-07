package com.hemolife.dto.api;

import com.hemolife.dto.RespostaOperacao;

public record ApiResposta(boolean success, String message) {
    public static ApiResposta de(RespostaOperacao<?> resposta) {
        return new ApiResposta(resposta.sucesso(), resposta.mensagem());
    }

    public static ApiResposta sucesso(String mensagem) {
        return new ApiResposta(true, mensagem);
    }

    public static ApiResposta erro(String mensagem) {
        return new ApiResposta(false, mensagem);
    }
}
