package com.hemolife.factory;

import com.hemolife.dto.RespostaOperacao;

public class AlertaRespostaFactory extends RespostaFactory {

    @Override
    protected <T> RespostaOperacao<T> criarResposta(String texto, T dados) {
        return new RespostaOperacao<>(false, "Alerta: " + texto, null);
    }
}
