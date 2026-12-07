package com.hemolife.strategy;

import com.hemolife.dto.UsuarioResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class ValidadorTipoSanguineoStrategy implements ValidacaoDoadorStrategy {

    @Override
    public boolean validar(UsuarioResponse usuario) {
        return usuario.tipoSanguineo() != null && !usuario.tipoSanguineo().isBlank();
    }

    @Override
    public String mensagemErro() {
        return "O doador precisa ter tipo sanguineo cadastrado.";
    }
}
