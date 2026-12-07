package com.hemolife.builder;

import com.hemolife.model.PerfilUsuario;
import com.hemolife.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioBuilderTest {

    @Test
    void montaUsuarioPassoAPasso() {
        Usuario usuario = Usuario.builder()
                .nome("Ana")
                .email("ana@example.test")
                .senha("hash")
                .tipoSanguineo("O+")
                .perfil(PerfilUsuario.DOADOR)
                .build();

        assertThat(usuario.getNome()).isEqualTo("Ana");
        assertThat(usuario.getEmail()).isEqualTo("ana@example.test");
        assertThat(usuario.getTipoSanguineo()).isEqualTo("O+");
        assertThat(usuario.getPerfil()).isEqualTo(PerfilUsuario.DOADOR);
        assertThat(usuario.isTipoSanguineoValidoParaPerfil()).isTrue();
    }

    @Test
    void adminNaoPrecisaDeTipoSanguineo() {
        Usuario admin = Usuario.builder()
                .nome("Admin")
                .email("admin@example.test")
                .senha("hash")
                .perfil(PerfilUsuario.ADMIN)
                .build();

        assertThat(admin.getTipoSanguineo()).isNull();
        assertThat(admin.isTipoSanguineoValidoParaPerfil()).isTrue();
    }
}
