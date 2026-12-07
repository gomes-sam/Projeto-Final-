package com.hemolife.iterator;

import com.hemolife.dto.ExameResponse;
import com.hemolife.model.StatusExame;

import java.util.List;

public class AgendaDeExames implements Agregado<ExameResponse> {
    private final List<ExameResponse> exames;

    public AgendaDeExames(List<ExameResponse> exames) {
        this.exames = List.copyOf(exames);
    }

    @Override
    public Iterador<ExameResponse> criarIterador() {
        return new IteradorDeExames(exames, exame -> true);
    }

    public Iterador<ExameResponse> criarIteradorDeAgendados() {
        return new IteradorDeExames(exames, exame -> exame.status() == StatusExame.AGENDADO);
    }

    public int tamanho() {
        return exames.size();
    }
}
