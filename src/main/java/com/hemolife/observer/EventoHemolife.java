package com.hemolife.observer;

import java.util.Objects;

public record EventoHemolife(TipoEvento tipo, Long usuarioId, String mensagem) {
    public EventoHemolife {
        Objects.requireNonNull(tipo, "O tipo do evento deve ser informado.");
        Objects.requireNonNull(usuarioId, "O usuario do evento deve ser informado.");
        Objects.requireNonNull(mensagem, "A mensagem do evento deve ser informada.");
    }
}
