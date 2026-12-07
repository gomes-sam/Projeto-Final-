package com.hemolife.service;

import com.hemolife.exception.DadosInvalidosException;
import com.hemolife.model.PerfilUsuario;
import com.hemolife.model.Usuario;
import com.hemolife.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioContatoTest {
    @Mock private UsuarioRepository repository;
    private UsuarioService service;

    @BeforeEach
    void preparar() {
        service = new UsuarioService(repository, new BCryptPasswordEncoder(4));
    }

    @Test
    void cadastraDoadorComTelefoneECidade() throws Exception {
        when(repository.saveAndFlush(any())).thenAnswer(i -> ServiceFixtures.comId(i.getArgument(0), 5));

        var resposta = service.cadastrar("Ana", "ana@example.test", "senha", "o-", "doador",
                " (11) 99999-0000 ", " Sao Paulo ");

        var captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getTipoSanguineo()).isEqualTo("O-");
        assertThat(resposta.telefone()).isEqualTo("(11) 99999-0000");
        assertThat(resposta.cidade()).isEqualTo("Sao Paulo");
        assertThat(resposta.perfil()).isEqualTo(PerfilUsuario.DOADOR);
        assertThat(resposta.id()).isEqualTo(5L);
    }

    @Test
    void contatoEmBrancoViraNulo() throws Exception {
        when(repository.saveAndFlush(any())).thenAnswer(i -> ServiceFixtures.comId(i.getArgument(0), 6));

        var resposta = service.cadastrar("Ana", "ana@example.test", "senha", "A+", "doador", " ", null);

        assertThat(resposta.telefone()).isNull();
        assertThat(resposta.cidade()).isNull();
    }

    @Test
    void recusaTipoSanguineoInexistente() {
        assertThatThrownBy(() -> service.cadastrar("Ana", "ana@example.test", "senha", "X+", "doador", null, null))
                .isInstanceOf(DadosInvalidosException.class)
                .hasMessageContaining("Tipo sanguineo invalido");
        verifyNoInteractions(repository);
    }

    @Test
    void recusaTelefoneMuitoLongo() {
        assertThatThrownBy(() -> service.cadastrar("Ana", "ana@example.test", "senha", "A+", "doador",
                "1".repeat(31), null))
                .isInstanceOf(DadosInvalidosException.class)
                .hasMessageContaining("telefone");
    }

    @Test
    void listaTodosComDetalhes() {
        Usuario usuario = Usuario.builder().nome("Ana").email("ana@example.test").senha("hash")
                .tipoSanguineo("O+").perfil(PerfilUsuario.DOADOR).telefone("11").cidade("Osasco").build();
        when(repository.findAllByOrderByNomeAsc()).thenReturn(List.of(usuario));

        assertThat(service.listarTodos()).singleElement()
                .satisfies(detalhe -> assertThat(detalhe.cidade()).isEqualTo("Osasco"));
    }
}
