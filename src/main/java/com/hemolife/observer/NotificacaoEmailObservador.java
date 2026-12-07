package com.hemolife.observer;

import com.hemolife.adapter.NotificadorAdapter;
import com.hemolife.dto.UsuarioResponse;
import com.hemolife.service.UsuarioService;
import org.springframework.stereotype.Component;

@Component
public class NotificacaoEmailObservador implements Observador {
    private final NotificadorAdapter notificador;
    private final UsuarioService usuarioService;

    public NotificacaoEmailObservador(NotificadorAdapter notificador, UsuarioService usuarioService) {
        this.notificador = notificador;
        this.usuarioService = usuarioService;
    }

    @Override
    public void atualizar(EventoHemolife evento) {
        UsuarioResponse usuario = usuarioService.buscarPorId(evento.usuarioId());
        notificador.enviarNotificacao(usuario.email(), evento.mensagem());
    }
}
