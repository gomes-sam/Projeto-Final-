package com.hemolife.command;

import com.hemolife.dto.ExameResponse;
import com.hemolife.dto.InscricaoResponse;
import com.hemolife.exception.InscricaoDuplicadaException;
import com.hemolife.model.StatusExame;
import com.hemolife.observer.EventoHemolife;
import com.hemolife.observer.PublicadorDeEventos;
import com.hemolife.observer.TipoEvento;
import com.hemolife.service.ExameService;
import com.hemolife.service.InscricaoService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ComandosTest {
    private final InscricaoService inscricoes = mock(InscricaoService.class);
    private final ExameService exames = mock(ExameService.class);
    private final List<EventoHemolife> eventos = new ArrayList<>();
    private final PublicadorDeEventos publicador = new PublicadorDeEventos(List.of(eventos::add));
    private final ExecutorDeComandos executor = new ExecutorDeComandos();
    private final LocalDate data = LocalDate.now().plusDays(3);

    @Test
    void inscreverExecutaNotificaEPodeSerDesfeito() {
        when(inscricoes.inscrever(1L, 2L)).thenReturn(new InscricaoResponse(9L, 1L, 2L));

        InscricaoResponse resposta = executor.executar(new InscreverComando(inscricoes, publicador, 1L, 2L));
        assertThat(resposta.id()).isEqualTo(9L);
        assertThat(executor.tamanhoDoHistorico(1L)).isEqualTo(1);

        assertThat(executor.desfazerUltimo(1L)).contains("InscreverComando");
        verify(inscricoes).cancelar(1L, 2L);
        assertThat(eventos).extracting(EventoHemolife::tipo)
                .containsExactly(TipoEvento.INSCRICAO_CRIADA, TipoEvento.INSCRICAO_CANCELADA);
        assertThat(executor.tamanhoDoHistorico(1L)).isZero();
    }

    @Test
    void agendarExameExecutaNotificaEDesfazCancelandoOExameCriado() {
        when(exames.agendar(1L, 2L, 3L, data, "09:00")).thenReturn(exame(StatusExame.AGENDADO));

        executor.executar(new AgendarExameComando(exames, publicador, 1L, 2L, 3L, data, "09:00"));
        executor.desfazerUltimo(1L);

        verify(exames).cancelar(1L, 7L);
        assertThat(eventos).extracting(EventoHemolife::tipo)
                .containsExactly(TipoEvento.EXAME_AGENDADO, TipoEvento.EXAME_CANCELADO);
    }

    @Test
    void comandosDeCancelamentoExecutamENotificamMasNaoEntramNoHistorico() {
        when(exames.cancelar(1L, 7L)).thenReturn(exame(StatusExame.CANCELADO));

        executor.executar(new CancelarInscricaoComando(inscricoes, publicador, 1L, 2L));
        ExameResponse cancelado = executor.executar(new CancelarExameComando(exames, publicador, 1L, 7L));

        verify(inscricoes).cancelar(1L, 2L);
        assertThat(cancelado.status()).isEqualTo(StatusExame.CANCELADO);
        assertThat(eventos).extracting(EventoHemolife::tipo)
                .containsExactly(TipoEvento.INSCRICAO_CANCELADA, TipoEvento.EXAME_CANCELADO);
        assertThat(executor.tamanhoDoHistorico(1L)).isZero();
    }

    @Test
    void comandoQueFalhaNaoNotificaNemEntraNoHistorico() {
        when(inscricoes.inscrever(1L, 2L)).thenThrow(new InscricaoDuplicadaException());

        assertThatThrownBy(() -> executor.executar(new InscreverComando(inscricoes, publicador, 1L, 2L)))
                .isInstanceOf(InscricaoDuplicadaException.class);

        assertThat(eventos).isEmpty();
        assertThat(executor.tamanhoDoHistorico(1L)).isZero();
    }

    @Test
    void desfazerSemHistoricoNaoFazNada() {
        assertThat(executor.desfazerUltimo(1L)).isEmpty();
        verifyNoInteractions(inscricoes, exames);
    }

    @Test
    void desfazSempreOUltimoComandoPrimeiro() {
        when(inscricoes.inscrever(any(), any())).thenReturn(new InscricaoResponse(9L, 1L, 2L));
        when(exames.agendar(1L, 2L, 3L, data, "09:00")).thenReturn(exame(StatusExame.AGENDADO));
        executor.executar(new InscreverComando(inscricoes, publicador, 1L, 2L));
        executor.executar(new AgendarExameComando(exames, publicador, 1L, 2L, 3L, data, "09:00"));

        assertThat(executor.desfazerUltimo(1L)).contains("AgendarExameComando");
        assertThat(executor.desfazerUltimo(1L)).contains("InscreverComando");
    }

    private ExameResponse exame(StatusExame status) {
        return new ExameResponse(7L, 1L, 2L, 3L, data, "09:00", status, null, null);
    }

    @Test
    void historicoEhSeparadoPorUsuario() {
        when(inscricoes.inscrever(any(), any())).thenReturn(new InscricaoResponse(9L, 1L, 2L));
        executor.executar(new InscreverComando(inscricoes, publicador, 1L, 2L));

        assertThat(executor.desfazerUltimo(99L)).isEmpty();
        assertThat(executor.tamanhoDoHistorico(1L)).isEqualTo(1);
        verify(inscricoes, never()).cancelar(any(), any());
    }
}
