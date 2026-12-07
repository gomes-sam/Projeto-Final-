package com.hemolife.iterator;

import com.hemolife.dto.ExameResponse;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

public class IteradorDeExames implements Iterador<ExameResponse> {
    private final List<ExameResponse> exames;
    private final Predicate<ExameResponse> filtro;
    private int posicao;

    public IteradorDeExames(List<ExameResponse> exames, Predicate<ExameResponse> filtro) {
        this.exames = exames;
        this.filtro = filtro;
        avancarAteProximoValido();
    }

    @Override
    public boolean temProximo() {
        return posicao < exames.size();
    }

    @Override
    public ExameResponse proximo() {
        if (!temProximo()) {
            throw new NoSuchElementException("Nao ha mais exames para percorrer.");
        }
        ExameResponse atual = exames.get(posicao);
        posicao++;
        avancarAteProximoValido();
        return atual;
    }

    private void avancarAteProximoValido() {
        while (posicao < exames.size() && !filtro.test(exames.get(posicao))) {
            posicao++;
        }
    }
}
