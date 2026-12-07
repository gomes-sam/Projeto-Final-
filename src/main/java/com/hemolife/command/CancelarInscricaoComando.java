package com.hemolife.command;

import com.hemolife.observer.EventoHemolife;
import com.hemolife.observer.PublicadorDeEventos;
import com.hemolife.observer.TipoEvento;
import com.hemolife.service.InscricaoService;

public class CancelarInscricaoComando implements Comando<Void> {
    private final InscricaoService inscricaoService;
    private final PublicadorDeEventos eventos;
    private final Long usuarioId;
    private final Long ongId;

    public CancelarInscricaoComando(InscricaoService inscricaoService, PublicadorDeEventos eventos,
                                    Long usuarioId, Long ongId) {
        this.inscricaoService = inscricaoService;
        this.eventos = eventos;
        this.usuarioId = usuarioId;
        this.ongId = ongId;
    }

    @Override
    public Void executar() {
        inscricaoService.cancelar(usuarioId, ongId);
        eventos.notificar(new EventoHemolife(TipoEvento.INSCRICAO_CANCELADA, usuarioId,
                "Sua inscricao na ONG " + ongId + " foi cancelada."));
        return null;
    }

    @Override
    public Long usuarioId() {
        return usuarioId;
    }
}
