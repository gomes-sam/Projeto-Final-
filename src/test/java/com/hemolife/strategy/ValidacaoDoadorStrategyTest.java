package com.hemolife.strategy;

import com.hemolife.dto.UsuarioResponse;
import com.hemolife.model.PerfilUsuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ValidacaoDoadorStrategyTest {
    private final ValidacaoDoadorStrategy perfil = new ValidadorPerfilDoadorStrategy();
    private final ValidacaoDoadorStrategy tipoSanguineo = new ValidadorTipoSanguineoStrategy();

    @Test
    void doadorComTipoSanguineoPassaNasDuasEstrategias() {
        var doador = new UsuarioResponse(1L, "Ana", "ana@example.test", "O+", PerfilUsuario.DOADOR);
        assertThat(perfil.validar(doador)).isTrue();
        assertThat(tipoSanguineo.validar(doador)).isTrue();
    }

    @Test
    void adminNaoPassaNaEstrategiaDePerfil() {
        var admin = new UsuarioResponse(2L, "Admin", "admin@example.test", null, PerfilUsuario.ADMIN);
        assertThat(perfil.validar(admin)).isFalse();
        assertThat(perfil.mensagemErro()).contains("doador");
    }

    @Test
    void tipoSanguineoEmBrancoNaoPassa() {
        var usuario = new UsuarioResponse(3L, "Bia", "bia@example.test", "  ", PerfilUsuario.DOADOR);
        assertThat(tipoSanguineo.validar(usuario)).isFalse();
        assertThat(tipoSanguineo.mensagemErro()).contains("tipo sanguineo");
    }
}
