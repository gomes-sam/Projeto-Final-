package com.hemolife.command;

import com.hemolife.dto.InscricaoResponse;
import com.hemolife.observer.EventoHemolife;
import com.hemolife.observer.PublicadorDeEventos;
import com.hemolife.observer.TipoEvento;
import com.hemolife.service.InscricaoService;

public class InscreverComando implements ComandoDesfazivel<InscricaoResponse> {
    private final InscricaoService inscricaoService;
    private final PublicadorDeEventos eventos;
    private final Long usuarioId;
    private final Long ongId;
    private InscricaoResponse resultado;

    public InscreverComando(InscricaoService inscricaoService, PublicadorDeEventos eventos, Long usuarioId, Long ongId) {
        this.inscricaoService = inscricaoService;
        this.eventos = eventos;
        this.usuarioId = usuarioId;
        this.ongId = ongId;
    }

    @Override
    public InscricaoResponse executar() {
        resultado = inscricaoService.inscrever(usuarioId, ongId);
        eventos.notificar(new EventoHemolife(TipoEvento.INSCRICAO_CRIADA, usuarioId,
                "Sua inscricao na ONG " + ongId + " foi confirmada."));
        return resultado;
    }

    @Override
    public void desfazer() {
        if (resultado == null) {
            return;
        }
        inscricaoService.cancelar(usuarioId, ongId);
        eventos.notificar(new EventoHemolife(TipoEvento.INSCRICAO_CANCELADA, usuarioId,
                "Sua inscricao na ONG " + ongId + " foi desfeita."));
        resultado = null;
    }

    @Override
    public Long usuarioId() {
        return usuarioId;
    }
}
