package com.hemolife.observer;

import com.hemolife.adapter.NotificadorAdapter;
import com.hemolife.dto.UsuarioResponse;
import com.hemolife.model.PerfilUsuario;
import com.hemolife.service.UsuarioService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PublicadorDeEventosTest {
    private final EventoHemolife evento = new EventoHemolife(TipoEvento.EXAME_AGENDADO, 1L, "Exame agendado.");

    @Test
    void notificaTodosOsObservadoresInscritos() {
        List<EventoHemolife> recebidosA = new ArrayList<>();
        List<EventoHemolife> recebidosB = new ArrayList<>();
        PublicadorDeEventos publicador = new PublicadorDeEventos(List.of(recebidosA::add, recebidosB::add));

        publicador.notificar(evento);

        assertThat(recebidosA).containsExactly(evento);
        assertThat(recebidosB).containsExactly(evento);
    }

    @Test
    void observadorRemovidoNaoRecebeMaisEventos() {
        List<EventoHemolife> recebidos = new ArrayList<>();
        Observador observador = recebidos::add;
        PublicadorDeEventos publicador = new PublicadorDeEventos(List.of());
        publicador.adicionar(observador);
        publicador.notificar(evento);
        publicador.remover(observador);
        publicador.notificar(evento);

        assertThat(recebidos).hasSize(1);
        assertThat(publicador.quantidadeDeObservadores()).isZero();
    }

    @Test
    void falhaDeUmObservadorNaoImpedeOsOutros() {
        List<EventoHemolife> recebidos = new ArrayList<>();
        Observador quebrado = e -> {
            throw new IllegalStateException("falhou");
        };
        PublicadorDeEventos publicador = new PublicadorDeEventos(List.of(quebrado, recebidos::add));

        publicador.notificar(evento);

        assertThat(recebidos).containsExactly(evento);
    }

    @Test
    void auditoriaGuardaOsEventosRecebidos() {
        AuditoriaObservador auditoria = new AuditoriaObservador();
        auditoria.atualizar(evento);
        assertThat(auditoria.registros()).containsExactly(evento);
    }

    @Test
    void notificacaoPorEmailUsaOAdapterComOEmailDoUsuario() {
        NotificadorAdapter notificador = mock(NotificadorAdapter.class);
        UsuarioService usuarios = mock(UsuarioService.class);
        when(usuarios.buscarPorId(1L))
                .thenReturn(new UsuarioResponse(1L, "Ana", "ana@example.test", "O+", PerfilUsuario.DOADOR));

        new NotificacaoEmailObservador(notificador, usuarios).atualizar(evento);

        verify(notificador).enviarNotificacao("ana@example.test", "Exame agendado.");
    }
}
