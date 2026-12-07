package com.hemolife.template;

import java.util.List;

public abstract class ProcessadorRelatorioTemplate {

    public final String gerarRelatorio(Long usuarioId) {
        List<String> linhas = carregarDados(usuarioId);
        StringBuilder relatorio = new StringBuilder();
        relatorio.append(cabecalho(usuarioId)).append('\n');
        if (linhas.isEmpty()) {
            relatorio.append(mensagemSemDados()).append('\n');
        } else {
            for (String linha : linhas) {
                relatorio.append("- ").append(linha).append('\n');
            }
        }
        relatorio.append(rodape(linhas.size()));
        return relatorio.toString();
    }

    protected abstract String cabecalho(Long usuarioId);

    protected abstract List<String> carregarDados(Long usuarioId);

    protected String mensagemSemDados() {
        return "Nenhum registro encontrado.";
    }

    protected String rodape(int total) {
        return "Total de registros: " + total;
    }
}
