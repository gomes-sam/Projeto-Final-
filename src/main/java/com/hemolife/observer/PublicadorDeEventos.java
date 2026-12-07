package com.hemolife.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class PublicadorDeEventos {
    private static final Logger log = LoggerFactory.getLogger(PublicadorDeEventos.class);

    private final List<Observador> observadores;

    @Autowired
    public PublicadorDeEventos(ObjectProvider<Observador> observadores) {
        this(observadores.orderedStream().toList());
    }

    public PublicadorDeEventos(List<Observador> observadores) {
        this.observadores = new CopyOnWriteArrayList<>(observadores);
    }

    public void adicionar(Observador observador) {
        observadores.add(Objects.requireNonNull(observador));
    }

    public void remover(Observador observador) {
        observadores.remove(observador);
    }

    public int quantidadeDeObservadores() {
        return observadores.size();
    }

    public void notificar(EventoHemolife evento) {
        for (Observador observador : observadores) {
            try {
                observador.atualizar(evento);
            } catch (RuntimeException exception) {
                log.warn("Observador {} falhou: {}", observador.getClass().getSimpleName(), exception.getMessage());
            }
        }
    }
}
