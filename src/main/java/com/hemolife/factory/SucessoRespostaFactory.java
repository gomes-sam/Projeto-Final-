package com.hemolife.factory;

import com.hemolife.dto.RespostaOperacao;

public class SucessoRespostaFactory extends RespostaFactory {

    @Override
    protected <T> RespostaOperacao<T> criarResposta(String texto, T dados) {
        return new RespostaOperacao<>(true, "Sucesso: " + texto, dados);
    }
}
