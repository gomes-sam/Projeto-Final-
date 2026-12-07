package com.hemolife.facade;

import com.hemolife.command.ExecutorDeComandos;
import com.hemolife.dto.ExameResponse;
import com.hemolife.dto.InscricaoResponse;
import com.hemolife.dto.UsuarioResponse;
import com.hemolife.exception.InscricaoDuplicadaException;
import com.hemolife.model.PerfilUsuario;
import com.hemolife.model.StatusExame;
import com.hemolife.observer.EventoHemolife;
import com.hemolife.observer.PublicadorDeEventos;
import com.hemolife.observer.TipoEvento;
import com.hemolife.service.ExameService;
import com.hemolife.service.InscricaoService;
import com.hemolife.service.UsuarioService;
import com.hemolife.strategy.ValidadorPerfilDoadorStrategy;
import com.hemolife.strategy.ValidadorTipoSanguineoStrategy;
import com.hemolife.template.RelatorioExamesUsuario;
import com.hemolife.template.RelatorioOngsUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DoacaoFacadeTest {
    private final UsuarioService usuarios = mock(UsuarioService.class);
    private final InscricaoService inscricoes = mock(InscricaoService.class);
    private final ExameService exames = mock(ExameService.class);
    private final List<EventoHemolife> eventos = new ArrayList<>();
    private final ExecutorDeComandos executor = new ExecutorDeComandos();
    private final LocalDate data = LocalDate.now().plusDays(5);
    private DoacaoFacade facade;

    @BeforeEach
    void criarFacade() {
        facade = new DoacaoFacade(usuarios, inscricoes, exames,
                List.of(new ValidadorPerfilDoadorStrategy(), new ValidadorTipoSanguineoStrategy()),
                executor, new PublicadorDeEventos(List.of(eventos::add)),
                new RelatorioExamesUsuario(exames), new RelatorioOngsUsuario(inscricoes));
    }

    @Test
    void inscreveDoadorValidoPorComandoENotificaObservadores() {
        when(usuarios.buscarPorId(1L)).thenReturn(doador());
        when(inscricoes.inscrever(1L, 2L)).thenReturn(new InscricaoResponse(9L, 1L, 2L));

        var resposta = facade.inscreverDoador(1L, 2L);

        assertThat(resposta.mensagem()).isEqualTo("Sucesso: Inscricao realizada para Ana.");
        assertThat(eventos).extracting(EventoHemolife::tipo).containsExactly(TipoEvento.INSCRICAO_CRIADA);
        assertThat(executor.tamanhoDoHistorico(1L)).isEqualTo(1);
    }

    @Test
    void adminRecebeAlertaDaStrategyENadaEhGravado() {
        when(usuarios.buscarPorId(3L))
                .thenReturn(new UsuarioResponse(3L, "Admin", "admin@example.test", null, PerfilUsuario.ADMIN));

        var resposta = facade.inscreverDoador(3L, 2L);

        assertThat(resposta.mensagem()).isEqualTo("Alerta: Somente usuarios com perfil doador podem realizar doacoes.");
        verifyNoInteractions(inscricoes);
        assertThat(eventos).isEmpty();
    }

    @Test
    void erroDeNegocioViraAlerta() {
        when(usuarios.buscarPorId(1L)).thenReturn(doador());
        when(inscricoes.inscrever(1L, 2L)).thenThrow(new InscricaoDuplicadaException());

        assertThat(facade.inscreverDoador(1L, 2L).mensagem()).startsWith("Alerta: ");
        assertThat(eventos).isEmpty();
    }

    @Test
    void agendaExameEDesfazAUltimaOperacao() {
        when(usuarios.buscarPorId(1L)).thenReturn(doador());
        when(exames.agendar(1L, 2L, 3L, data, "10:00")).thenReturn(exame(7L, StatusExame.AGENDADO));

        assertThat(facade.agendarExame(1L, 2L, 3L, data, "10:00").mensagem())
                .isEqualTo("Sucesso: Exame agendado para " + data + " as 10:00.");
        assertThat(facade.desfazerUltimaOperacao(1L).mensagem())
                .isEqualTo("Sucesso: Operacao desfeita: AgendarExameComando.");
        verify(exames).cancelar(1L, 7L);
        assertThat(facade.desfazerUltimaOperacao(1L).mensagem()).isEqualTo("Alerta: Nenhuma operacao para desfazer.");
    }

    @Test
    void doadorSemTipoSanguineoNaoAgendaExame() {
        when(usuarios.buscarPorId(1L))
                .thenReturn(new UsuarioResponse(1L, "Ana", "ana@example.test", null, PerfilUsuario.DOADOR));

        assertThat(facade.agendarExame(1L, 2L, 3L, data, "10:00").mensagem())
                .isEqualTo("Alerta: O doador precisa ter tipo sanguineo cadastrado.");
        verify(exames, never()).agendar(any(), any(), any(), any(), any());
    }

    @Test
    void cancelaInscricaoEExame() {
        when(exames.cancelar(1L, 7L)).thenReturn(exame(7L, StatusExame.CANCELADO));

        assertThat(facade.cancelarInscricao(1L, 2L).mensagem()).isEqualTo("Sucesso: Inscricao cancelada.");
        assertThat(facade.cancelarExame(1L, 7L).mensagem()).startsWith("Sucesso: Exame de " + data);
        assertThat(eventos).extracting(EventoHemolife::tipo)
                .containsExactly(TipoEvento.INSCRICAO_CANCELADA, TipoEvento.EXAME_CANCELADO);
    }

    @Test
    void proximoExameUsaOIteradorDeAgendados() {
        when(exames.listarDoUsuario(1L)).thenReturn(List.of(
                exame(5L, StatusExame.CANCELADO), exame(6L, StatusExame.AGENDADO)));

        assertThat(facade.proximoExame(1L).mensagem()).isEqualTo("Sucesso: Proximo exame em " + data + " as 10:00.");
    }

    @Test
    void semExameAgendadoRetornaAlerta() {
        when(exames.listarDoUsuario(1L)).thenReturn(List.of(exame(5L, StatusExame.CANCELADO)));

        assertThat(facade.proximoExame(1L).mensagem()).isEqualTo("Alerta: Nenhum exame agendado.");
    }

    @Test
    void relatoriosUsamOTemplateMethod() {
        when(exames.listarDoUsuario(1L)).thenReturn(List.of());
        when(inscricoes.listarOngsDoUsuario(1L)).thenReturn(List.of());

        assertThat(facade.relatorioDeExames(1L)).startsWith("Relatorio de exames do usuario 1");
        assertThat(facade.relatorioDeOngs(1L)).startsWith("Relatorio de ONGs do usuario 1");
    }

    private static UsuarioResponse doador() {
        return new UsuarioResponse(1L, "Ana", "ana@example.test", "O+", PerfilUsuario.DOADOR);
    }

    private ExameResponse exame(Long id, StatusExame status) {
        return new ExameResponse(id, 1L, 2L, 3L, data, "10:00", status, null, null);
    }
}
