package com.hemolife.integracao;

import com.hemolife.adapter.NotificadorAdapter;
import com.hemolife.command.ExecutorDeComandos;
import com.hemolife.facade.DoacaoFacade;
import com.hemolife.model.StatusExame;
import com.hemolife.observer.AuditoriaObservador;
import com.hemolife.observer.EventoHemolife;
import com.hemolife.observer.PublicadorDeEventos;
import com.hemolife.observer.TipoEvento;
import com.hemolife.repository.ExameRepository;
import com.hemolife.service.OngService;
import com.hemolife.service.UnidadeService;
import com.hemolife.service.UsuarioService;
import com.hemolife.strategy.ValidacaoDoadorStrategy;
import com.hemolife.support.PostgresPersistenceTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "POSTGRES_USER=teste",
        "POSTGRES_PASSWORD=teste",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "hemolife.dados-iniciais.unidades=false"
})
@Import(PostgresPersistenceTestConfig.class)
class FluxoDoacaoIntegracaoTest {
    @Autowired private DoacaoFacade facade;
    @Autowired private UsuarioService usuarioService;
    @Autowired private OngService ongService;
    @Autowired private UnidadeService unidadeService;
    @Autowired private ExameRepository exames;
    @Autowired private AuditoriaObservador auditoria;
    @Autowired private PublicadorDeEventos publicador;
    @Autowired private ExecutorDeComandos executor;
    @Autowired private NotificadorAdapter notificador;
    @Autowired private List<ValidacaoDoadorStrategy> validacoes;

    @Test
    void aplicacaoSobeComTodosOsPadroesLigados() {
        assertThat(publicador.quantidadeDeObservadores()).isEqualTo(2);
        assertThat(validacoes).hasSize(2);
        assertThat(notificador).isNotNull();
    }

    @Test
    void fluxoCompletoDeDoacao() {
        var doador = usuarioService.criar("Ana", "ana.fluxo@example.test", "senha", "O+", "DOADOR");
        var admin = usuarioService.criar("Admin", "admin.fluxo@example.test", "senha", null, "ADMIN");
        var ong = ongService.cadastrar("Vida", "vida.fluxo@example.test", "senha", "12345678000100");
        var unidade = unidadeService.criar("Centro", "11999999999", "Rua A, 1");
        LocalDate data = LocalDate.now().plusDays(2);

        assertThat(facade.inscreverDoador(doador.id(), ong.id()).mensagem())
                .isEqualTo("Sucesso: Inscricao realizada para Ana.");
        assertThat(facade.inscreverDoador(admin.id(), ong.id()).mensagem()).startsWith("Alerta: ");
        assertThat(facade.inscreverDoador(doador.id(), ong.id()).mensagem()).startsWith("Alerta: ");

        assertThat(facade.agendarExame(doador.id(), ong.id(), unidade.id(), data, "09:30").mensagem())
                .isEqualTo("Sucesso: Exame agendado para " + data + " as 09:30.");
        assertThat(facade.proximoExame(doador.id()).mensagem())
                .isEqualTo("Sucesso: Proximo exame em " + data + " as 09:30.");
        assertThat(facade.relatorioDeExames(doador.id())).contains(data + " as 09:30 (AGENDADO)");
        assertThat(facade.relatorioDeOngs(doador.id())).contains("Vida (CNPJ 12345678000100)");
        assertThat(executor.tamanhoDoHistorico(doador.id())).isEqualTo(2);

        assertThat(facade.desfazerUltimaOperacao(doador.id()).mensagem())
                .isEqualTo("Sucesso: Operacao desfeita: AgendarExameComando.");
        assertThat(exames.findByUsuarioIdOrderByDataExameAscHorarioAsc(doador.id()))
                .extracting(exame -> exame.getStatus()).containsExactly(StatusExame.CANCELADO);
        assertThat(facade.proximoExame(doador.id()).mensagem()).isEqualTo("Alerta: Nenhum exame agendado.");

        assertThat(facade.cancelarInscricao(doador.id(), ong.id()).mensagem()).isEqualTo("Sucesso: Inscricao cancelada.");
        assertThat(facade.relatorioDeOngs(doador.id())).contains("O usuario nao esta inscrito em nenhuma ONG.");

        assertThat(auditoria.registros()).extracting(EventoHemolife::tipo).containsSubsequence(
                TipoEvento.INSCRICAO_CRIADA, TipoEvento.EXAME_AGENDADO,
                TipoEvento.EXAME_CANCELADO, TipoEvento.INSCRICAO_CANCELADA);
    }
}
