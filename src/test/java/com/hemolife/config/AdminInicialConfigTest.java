package com.hemolife.config;

import com.hemolife.model.PerfilUsuario;
import com.hemolife.model.Usuario;
import com.hemolife.repository.UsuarioRepository;
import com.hemolife.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminInicialConfigTest {
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final UsuarioService usuarioService = mock(UsuarioService.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final ApplicationArguments argumentos = mock(ApplicationArguments.class);

    private ApplicationRunner runner(String nome, String email, String senha) {
        return new AdminInicialConfig().criarAdminInicial(usuarios, usuarioService, encoder, nome, email, senha);
    }

    @Test
    void criaAdministradorQuandoEmailNaoExiste() throws Exception {
        when(usuarios.findByEmailIgnoreCase("admin@hemolife.test")).thenReturn(Optional.empty());

        runner("Admin", " admin@hemolife.test ", "Senha#2026").run(argumentos);

        verify(usuarioService).criar("Admin", "admin@hemolife.test", "Senha#2026", null, "admin");
        verify(usuarios, never()).save(any());
    }

    @Test
    void atualizaContaExistenteComSenhaEPerfilDasVariaveis() throws Exception {
        Usuario existente = Usuario.builder()
                .nome("Conta antiga")
                .email("admin@hemolife.test")
                .senha(encoder.encode("outra-senha"))
                .tipoSanguineo("O+")
                .perfil(PerfilUsuario.DOADOR)
                .build();
        when(usuarios.findByEmailIgnoreCase("admin@hemolife.test")).thenReturn(Optional.of(existente));

        runner("Administrador HemoLife", "admin@hemolife.test", "Senha#2026").run(argumentos);

        verify(usuarios).save(existente);
        verify(usuarioService, never()).criar(anyString(), anyString(), anyString(), any(), anyString());
        assertThat(existente.getPerfil()).isEqualTo(PerfilUsuario.ADMIN);
        assertThat(existente.getNome()).isEqualTo("Administrador HemoLife");
        assertThat(encoder.matches("Senha#2026", existente.getSenha())).isTrue();
    }

    @Test
    void naoAlteraAdministradorJaSincronizado() throws Exception {
        String hash = encoder.encode("Senha#2026");
        Usuario existente = Usuario.builder()
                .nome("Admin")
                .email("admin@hemolife.test")
                .senha(hash)
                .perfil(PerfilUsuario.ADMIN)
                .build();
        when(usuarios.findByEmailIgnoreCase("admin@hemolife.test")).thenReturn(Optional.of(existente));

        runner("Admin", "admin@hemolife.test", "Senha#2026").run(argumentos);

        verify(usuarios, never()).save(any());
        assertThat(existente.getSenha()).isEqualTo(hash);
    }

    @Test
    void ignoraQuandoVariaveisNaoForamDefinidas() throws Exception {
        runner("Admin", "", "").run(argumentos);

        verify(usuarios, never()).findByEmailIgnoreCase(anyString());
        verify(usuarioService, never()).criar(anyString(), anyString(), anyString(), any(), anyString());
    }
}
