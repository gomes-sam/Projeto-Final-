package com.hemolife.command;

import com.hemolife.dto.ExameResponse;
import com.hemolife.observer.EventoHemolife;
import com.hemolife.observer.PublicadorDeEventos;
import com.hemolife.observer.TipoEvento;
import com.hemolife.service.ExameService;

public class CancelarExameComando implements Comando<ExameResponse> {
    private final ExameService exameService;
    private final PublicadorDeEventos eventos;
    private final Long usuarioId;
    private final Long exameId;

    public CancelarExameComando(ExameService exameService, PublicadorDeEventos eventos, Long usuarioId, Long exameId) {
        this.exameService = exameService;
        this.eventos = eventos;
        this.usuarioId = usuarioId;
        this.exameId = exameId;
    }

    @Override
    public ExameResponse executar() {
        ExameResponse exame = exameService.cancelar(usuarioId, exameId);
        eventos.notificar(new EventoHemolife(TipoEvento.EXAME_CANCELADO, usuarioId,
                "Seu exame de " + exame.dataExame() + " as " + exame.horario() + " foi cancelado."));
        return exame;
    }

    @Override
    public Long usuarioId() {
        return usuarioId;
    }
}
