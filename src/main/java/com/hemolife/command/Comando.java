package com.hemolife.command;

public interface Comando<R> {
    R executar();

    Long usuarioId();
}
