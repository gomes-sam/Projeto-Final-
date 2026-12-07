package com.hemolife.command;

import com.hemolife.dto.ExameResponse;
import com.hemolife.observer.EventoHemolife;
import com.hemolife.observer.PublicadorDeEventos;
import com.hemolife.observer.TipoEvento;
import com.hemolife.service.ExameService;

import java.time.LocalDate;

public class AgendarExameComando implements ComandoDesfazivel<ExameResponse> {
    private final ExameService exameService;
    private final PublicadorDeEventos eventos;
    private final Long usuarioId;
    private final Long ongId;
    private final Long unidadeId;
    private final LocalDate dataExame;
    private final String horario;
    private ExameResponse resultado;

    public AgendarExameComando(ExameService exameService, PublicadorDeEventos eventos, Long usuarioId, Long ongId,
                               Long unidadeId, LocalDate dataExame, String horario) {
        this.exameService = exameService;
        this.eventos = eventos;
        this.usuarioId = usuarioId;
        this.ongId = ongId;
        this.unidadeId = unidadeId;
        this.dataExame = dataExame;
        this.horario = horario;
    }

    @Override
    public ExameResponse executar() {
        resultado = exameService.agendar(usuarioId, ongId, unidadeId, dataExame, horario);
        eventos.notificar(new EventoHemolife(TipoEvento.EXAME_AGENDADO, usuarioId,
                "Exame agendado para " + resultado.dataExame() + " as " + resultado.horario() + "."));
        return resultado;
    }

    @Override
    public void desfazer() {
        if (resultado == null) {
            return;
        }
        exameService.cancelar(usuarioId, resultado.id());
        eventos.notificar(new EventoHemolife(TipoEvento.EXAME_CANCELADO, usuarioId,
                "O agendamento do exame " + resultado.id() + " foi desfeito."));
        resultado = null;
    }

    @Override
    public Long usuarioId() {
        return usuarioId;
    }
}
