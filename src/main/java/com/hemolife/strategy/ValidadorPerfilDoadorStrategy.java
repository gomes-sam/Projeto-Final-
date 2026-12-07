package com.hemolife.strategy;

import com.hemolife.dto.UsuarioResponse;
import com.hemolife.model.PerfilUsuario;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class ValidadorPerfilDoadorStrategy implements ValidacaoDoadorStrategy {

    @Override
    public boolean validar(UsuarioResponse usuario) {
        return usuario.perfil() == PerfilUsuario.DOADOR;
    }

    @Override
    public String mensagemErro() {
        return "Somente usuarios com perfil doador podem realizar doacoes.";
    }
}
