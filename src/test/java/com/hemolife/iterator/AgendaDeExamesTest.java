package com.hemolife.iterator;

import com.hemolife.dto.ExameResponse;
import com.hemolife.model.StatusExame;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AgendaDeExamesTest {
    private final AgendaDeExames agenda = new AgendaDeExames(List.of(
            exame(1L, StatusExame.CANCELADO),
            exame(2L, StatusExame.AGENDADO),
            exame(3L, StatusExame.CANCELADO),
            exame(4L, StatusExame.AGENDADO)));

    @Test
    void iteradorPercorreTodosOsExamesNaOrdem() {
        assertThat(ids(agenda.criarIterador())).containsExactly(1L, 2L, 3L, 4L);
        assertThat(agenda.tamanho()).isEqualTo(4);
    }

    @Test
    void iteradorDeAgendadosPulaOsCancelados() {
        assertThat(ids(agenda.criarIteradorDeAgendados())).containsExactly(2L, 4L);
    }

    @Test
    void cadaIteradorTemSuaPropriaPosicao() {
        Iterador<ExameResponse> primeiro = agenda.criarIterador();
        primeiro.proximo();
        Iterador<ExameResponse> segundo = agenda.criarIterador();
        assertThat(segundo.proximo().id()).isEqualTo(1L);
        assertThat(primeiro.proximo().id()).isEqualTo(2L);
    }

    @Test
    void agendaVaziaNaoTemProximo() {
        Iterador<ExameResponse> iterador = new AgendaDeExames(List.of()).criarIterador();
        assertThat(iterador.temProximo()).isFalse();
        assertThatThrownBy(iterador::proximo).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void agendaNaoMudaQuandoAListaOriginalMuda() {
        List<ExameResponse> origem = new ArrayList<>(List.of(exame(1L, StatusExame.AGENDADO)));
        AgendaDeExames copia = new AgendaDeExames(origem);
        origem.add(exame(2L, StatusExame.AGENDADO));
        assertThat(copia.tamanho()).isEqualTo(1);
    }

    private static List<Long> ids(Iterador<ExameResponse> iterador) {
        List<Long> ids = new ArrayList<>();
        while (iterador.temProximo()) {
            ids.add(iterador.proximo().id());
        }
        return ids;
    }

    private static ExameResponse exame(Long id, StatusExame status) {
        return new ExameResponse(id, 1L, 2L, 3L, LocalDate.of(2030, 1, id.intValue()), "09:00", status, null, null);
    }
}
