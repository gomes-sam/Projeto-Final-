package com.hemolife.command;

public interface ComandoDesfazivel<R> extends Comando<R> {
    void desfazer();
}
