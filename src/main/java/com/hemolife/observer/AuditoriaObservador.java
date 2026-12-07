package com.hemolife.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class AuditoriaObservador implements Observador {
    private static final Logger log = LoggerFactory.getLogger(AuditoriaObservador.class);
    private static final int LIMITE_REGISTROS = 100;

    private final List<EventoHemolife> registros = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void atualizar(EventoHemolife evento) {
        log.info("[AUDITORIA] {} usuario={} - {}", evento.tipo(), evento.usuarioId(), evento.mensagem());
        synchronized (registros) {
            if (registros.size() == LIMITE_REGISTROS) {
                registros.remove(0);
            }
            registros.add(evento);
        }
    }

    public List<EventoHemolife> registros() {
        synchronized (registros) {
            return List.copyOf(registros);
        }
    }
}
