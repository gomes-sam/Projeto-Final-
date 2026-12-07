package com.hemolife.strategy;

import com.hemolife.dto.UsuarioResponse;

public interface ValidacaoDoadorStrategy {
    boolean validar(UsuarioResponse usuario);

    String mensagemErro();
}
