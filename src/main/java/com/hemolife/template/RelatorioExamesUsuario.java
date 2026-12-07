package com.hemolife.template;

import com.hemolife.dto.ExameResponse;
import com.hemolife.iterator.AgendaDeExames;
import com.hemolife.iterator.Iterador;
import com.hemolife.service.ExameService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RelatorioExamesUsuario extends ProcessadorRelatorioTemplate {
    private final ExameService exameService;

    public RelatorioExamesUsuario(ExameService exameService) {
        this.exameService = exameService;
    }

    @Override
    protected String cabecalho(Long usuarioId) {
        return "Relatorio de exames do usuario " + usuarioId;
    }

    @Override
    protected List<String> carregarDados(Long usuarioId) {
        AgendaDeExames agenda = new AgendaDeExames(exameService.listarDoUsuario(usuarioId));
        Iterador<ExameResponse> iterador = agenda.criarIterador();
        List<String> linhas = new ArrayList<>();
        while (iterador.temProximo()) {
            ExameResponse exame = iterador.proximo();
            linhas.add(exame.dataExame() + " as " + exame.horario() + " (" + exame.status() + ")");
        }
        return linhas;
    }

    @Override
    protected String mensagemSemDados() {
        return "Nenhum exame agendado.";
    }
}
