package com.hemolife.command;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Component
public class ExecutorDeComandos {
    private static final Logger log = LoggerFactory.getLogger(ExecutorDeComandos.class);
    private static final int LIMITE_HISTORICO = 50;

    private final Map<Long, Deque<ComandoDesfazivel<?>>> historicos = new HashMap<>();

    public <R> R executar(Comando<R> comando) {
        Objects.requireNonNull(comando, "O comando deve ser informado.");
        String nome = comando.getClass().getSimpleName();
        try {
            R resultado = comando.executar();
            log.info("Comando {} executado para o usuario {}", nome, comando.usuarioId());
            if (comando instanceof ComandoDesfazivel<?> desfazivel) {
                registrar(desfazivel);
            }
            return resultado;
        } catch (RuntimeException exception) {
            log.warn("Comando {} falhou: {}", nome, exception.getMessage());
            throw exception;
        }
    }

    public synchronized Optional<String> desfazerUltimo(Long usuarioId) {
        Deque<ComandoDesfazivel<?>> historico = historicos.get(usuarioId);
        if (historico == null || historico.isEmpty()) {
            return Optional.empty();
        }
        ComandoDesfazivel<?> comando = historico.peek();
        comando.desfazer();
        historico.poll();
        if (historico.isEmpty()) {
            historicos.remove(usuarioId);
        }
        String nome = comando.getClass().getSimpleName();
        log.info("Comando {} desfeito para o usuario {}", nome, usuarioId);
        return Optional.of(nome);
    }

    public synchronized int tamanhoDoHistorico(Long usuarioId) {
        Deque<ComandoDesfazivel<?>> historico = historicos.get(usuarioId);
        return historico == null ? 0 : historico.size();
    }

    private synchronized void registrar(ComandoDesfazivel<?> comando) {
        Deque<ComandoDesfazivel<?>> historico = historicos.computeIfAbsent(comando.usuarioId(), id -> new ArrayDeque<>());
        historico.push(comando);
        if (historico.size() > LIMITE_HISTORICO) {
            historico.removeLast();
        }
    }
}
