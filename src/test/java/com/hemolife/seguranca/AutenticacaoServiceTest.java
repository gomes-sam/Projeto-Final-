package com.hemolife.seguranca;

import com.hemolife.exception.CadastroAdminNegadoException;
import com.hemolife.exception.CredenciaisInvalidasException;
import com.hemolife.model.Ong;
import com.hemolife.model.PerfilUsuario;
import com.hemolife.model.Usuario;
import com.hemolife.repository.OngRepository;
import com.hemolife.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AutenticacaoServiceTest {
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final OngRepository ongs = mock(OngRepository.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final AutenticacaoService service = new AutenticacaoService(usuarios, ongs, encoder, "codigo-secreto");

    @Test
    void autenticaUsuarioComSenhaEPerfilCorretos() {
        when(usuarios.findByEmailIgnoreCase("ana@example.test")).thenReturn(Optional.of(doador()));

        UsuarioLogado logado = service.autenticarUsuario(" ANA@example.test ", "senha123", "doador");

        assertThat(logado.perfil()).isEqualTo("doador");
        assertThat(logado.nome()).isEqualTo("Ana");
        assertThat(logado.autoridades()).extracting(Object::toString).containsExactly("ROLE_DOADOR");
    }

    @Test
    void recusaSenhaErradaEmailInexistenteESenhaVazia() {
        when(usuarios.findByEmailIgnoreCase("ana@example.test")).thenReturn(Optional.of(doador()));
        when(usuarios.findByEmailIgnoreCase("nao@example.test")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.autenticarUsuario("ana@example.test", "errada", null))
                .isInstanceOf(CredenciaisInvalidasException.class).hasMessage("Email ou senha invalidos.");
        assertThatThrownBy(() -> service.autenticarUsuario("nao@example.test", "senha123", null))
                .isInstanceOf(CredenciaisInvalidasException.class).hasMessage("Email ou senha invalidos.");
        assertThatThrownBy(() -> service.autenticarUsuario("ana@example.test", "", null))
                .isInstanceOf(CredenciaisInvalidasException.class);
        assertThatThrownBy(() -> service.autenticarUsuario(null, "senha123", null))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }

    @Test
    void recusaPerfilDiferenteDoCadastrado() {
        when(usuarios.findByEmailIgnoreCase("ana@example.test")).thenReturn(Optional.of(doador()));

        assertThatThrownBy(() -> service.autenticarUsuario("ana@example.test", "senha123", "admin"))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("Esta conta nao tem o perfil selecionado.");
    }

    @Test
    void autenticaOng() {
        Ong ong = new Ong("Vida", "vida@example.test", encoder.encode("senha-ong"), "12.345.678/0001-90");
        when(ongs.findByEmailIgnoreCase("vida@example.test")).thenReturn(Optional.of(ong));

        UsuarioLogado logada = service.autenticarOng("vida@example.test", "senha-ong");

        assertThat(logada.perfil()).isEqualTo("ong");
        assertThat(logada.cnpj()).isEqualTo("12.345.678/0001-90");
        assertThatThrownBy(() -> service.autenticarOng("vida@example.test", "outra"))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }

    @Test
    void validaCodigoDeCadastroAdmin() {
        assertThatCode(() -> service.validarCodigoAdmin(" codigo-secreto ")).doesNotThrowAnyException();
        assertThatThrownBy(() -> service.validarCodigoAdmin("errado"))
                .isInstanceOf(CadastroAdminNegadoException.class);
        assertThatThrownBy(() -> service.validarCodigoAdmin(null))
                .isInstanceOf(CadastroAdminNegadoException.class);
    }

    @Test
    void cadastroAdminFicaDesativadoSemCodigoConfigurado() {
        AutenticacaoService semCodigo = new AutenticacaoService(usuarios, ongs, encoder, "");

        assertThatThrownBy(() -> semCodigo.validarCodigoAdmin(""))
                .isInstanceOf(CadastroAdminNegadoException.class)
                .hasMessage("Cadastro de admin desativado neste servidor.");
    }

    private Usuario doador() {
        return Usuario.builder()
                .nome("Ana")
                .email("ana@example.test")
                .senha(encoder.encode("senha123"))
                .tipoSanguineo("O+")
                .perfil(PerfilUsuario.DOADOR)
                .build();
    }
}
