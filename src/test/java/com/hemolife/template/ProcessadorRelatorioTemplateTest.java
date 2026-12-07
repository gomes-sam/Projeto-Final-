package com.hemolife.template;

import com.hemolife.dto.ExameResponse;
import com.hemolife.dto.OngResponse;
import com.hemolife.model.StatusExame;
import com.hemolife.service.ExameService;
import com.hemolife.service.InscricaoService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProcessadorRelatorioTemplateTest {

    @Test
    void metodoTemplateEhFinal() throws Exception {
        var metodo = ProcessadorRelatorioTemplate.class.getMethod("gerarRelatorio", Long.class);
        assertThat(Modifier.isFinal(metodo.getModifiers())).isTrue();
    }

    @Test
    void relatorioDeExamesSegueOsPassosDoTemplate() {
        ExameService exames = mock(ExameService.class);
        when(exames.listarDoUsuario(1L)).thenReturn(List.of(
                new ExameResponse(5L, 1L, 2L, 3L, LocalDate.of(2030, 1, 10), "09:30", StatusExame.AGENDADO, null, null),
                new ExameResponse(6L, 1L, 2L, 3L, LocalDate.of(2030, 2, 1), "10:00", StatusExame.CANCELADO, null, null)));

        String relatorio = new RelatorioExamesUsuario(exames).gerarRelatorio(1L);

        assertThat(relatorio).isEqualTo("""
                Relatorio de exames do usuario 1
                - 2030-01-10 as 09:30 (AGENDADO)
                - 2030-02-01 as 10:00 (CANCELADO)
                Total de registros: 2""");
    }

    @Test
    void relatorioDeExamesUsaOGanchoQuandoNaoHaDados() {
        ExameService exames = mock(ExameService.class);
        when(exames.listarDoUsuario(1L)).thenReturn(List.of());

        assertThat(new RelatorioExamesUsuario(exames).gerarRelatorio(1L)).isEqualTo("""
                Relatorio de exames do usuario 1
                Nenhum exame agendado.
                Total de registros: 0""");
    }

    @Test
    void relatorioDeOngsListaCadaOng() {
        InscricaoService inscricoes = mock(InscricaoService.class);
        when(inscricoes.listarOngsDoUsuario(1L))
                .thenReturn(List.of(new OngResponse(2L, "Vida", "vida@example.test", "12.345.678/0001-90")));

        assertThat(new RelatorioOngsUsuario(inscricoes).gerarRelatorio(1L)).isEqualTo("""
                Relatorio de ONGs do usuario 1
                - Vida (CNPJ 12.345.678/0001-90)
                Total de registros: 1""");
    }

    @Test
    void relatorioDeOngsUsaOGanchoQuandoNaoHaDados() {
        InscricaoService inscricoes = mock(InscricaoService.class);
        when(inscricoes.listarOngsDoUsuario(1L)).thenReturn(List.of());

        assertThat(new RelatorioOngsUsuario(inscricoes).gerarRelatorio(1L))
                .contains("O usuario nao esta inscrito em nenhuma ONG.");
    }
}
