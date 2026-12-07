package com.hemolife.template;

import com.hemolife.service.InscricaoService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RelatorioOngsUsuario extends ProcessadorRelatorioTemplate {
    private final InscricaoService inscricaoService;

    public RelatorioOngsUsuario(InscricaoService inscricaoService) {
        this.inscricaoService = inscricaoService;
    }

    @Override
    protected String cabecalho(Long usuarioId) {
        return "Relatorio de ONGs do usuario " + usuarioId;
    }

    @Override
    protected List<String> carregarDados(Long usuarioId) {
        return inscricaoService.listarOngsDoUsuario(usuarioId).stream()
                .map(ong -> ong.nome() + " (CNPJ " + ong.cnpj() + ")")
                .toList();
    }

    @Override
    protected String mensagemSemDados() {
        return "O usuario nao esta inscrito em nenhuma ONG.";
    }
}
