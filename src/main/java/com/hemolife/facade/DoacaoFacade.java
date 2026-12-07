package com.hemolife.facade;

import com.hemolife.command.AgendarExameComando;
import com.hemolife.command.CancelarExameComando;
import com.hemolife.command.CancelarInscricaoComando;
import com.hemolife.command.ExecutorDeComandos;
import com.hemolife.command.InscreverComando;
import com.hemolife.dto.ExameResponse;
import com.hemolife.dto.InscricaoResponse;
import com.hemolife.dto.RespostaOperacao;
import com.hemolife.dto.UsuarioResponse;
import com.hemolife.exception.DoadorInvalidoException;
import com.hemolife.exception.NegocioException;
import com.hemolife.exception.SemExameAgendadoException;
import com.hemolife.exception.SemOperacaoParaDesfazerException;
import com.hemolife.factory.AlertaRespostaFactory;
import com.hemolife.factory.RespostaFactory;
import com.hemolife.factory.SucessoRespostaFactory;
import com.hemolife.iterator.AgendaDeExames;
import com.hemolife.iterator.Iterador;
import com.hemolife.observer.PublicadorDeEventos;
import com.hemolife.service.ExameService;
import com.hemolife.service.InscricaoService;
import com.hemolife.service.UsuarioService;
import com.hemolife.strategy.ValidacaoDoadorStrategy;
import com.hemolife.template.RelatorioExamesUsuario;
import com.hemolife.template.RelatorioOngsUsuario;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

@Service
public class DoacaoFacade {
    private final UsuarioService usuarioService;
    private final InscricaoService inscricaoService;
    private final ExameService exameService;
    private final List<ValidacaoDoadorStrategy> validacoes;
    private final ExecutorDeComandos executor;
    private final PublicadorDeEventos eventos;
    private final RelatorioExamesUsuario relatorioExames;
    private final RelatorioOngsUsuario relatorioOngs;
    private final RespostaFactory respostaSucesso = new SucessoRespostaFactory();
    private final RespostaFactory respostaAlerta = new AlertaRespostaFactory();

    public DoacaoFacade(UsuarioService usuarioService, InscricaoService inscricaoService, ExameService exameService,
                        List<ValidacaoDoadorStrategy> validacoes, ExecutorDeComandos executor,
                        PublicadorDeEventos eventos, RelatorioExamesUsuario relatorioExames,
                        RelatorioOngsUsuario relatorioOngs) {
        this.usuarioService = usuarioService;
        this.inscricaoService = inscricaoService;
        this.exameService = exameService;
        this.validacoes = List.copyOf(validacoes);
        this.executor = executor;
        this.eventos = eventos;
        this.relatorioExames = relatorioExames;
        this.relatorioOngs = relatorioOngs;
    }

    public RespostaOperacao<InscricaoResponse> inscreverDoador(Long usuarioId, Long ongId) {
        return executarComValidacao(usuarioId, usuario -> {
            InscricaoResponse inscricao = executor.executar(
                    new InscreverComando(inscricaoService, eventos, usuarioId, ongId));
            return new Resultado<>("Inscricao realizada para " + usuario.nome() + ".", inscricao);
        });
    }

    public RespostaOperacao<Void> cancelarInscricao(Long usuarioId, Long ongId) {
        return executar(() -> {
            executor.executar(new CancelarInscricaoComando(inscricaoService, eventos, usuarioId, ongId));
            return new Resultado<Void>("Inscricao cancelada.", null);
        });
    }

    public RespostaOperacao<ExameResponse> agendarExame(Long usuarioId, Long ongId, Long unidadeId,
                                                        LocalDate dataExame, String horario) {
        return executarComValidacao(usuarioId, usuario -> {
            ExameResponse exame = executor.executar(new AgendarExameComando(
                    exameService, eventos, usuarioId, ongId, unidadeId, dataExame, horario));
            return new Resultado<>("Exame agendado para " + exame.dataExame() + " as " + exame.horario() + ".", exame);
        });
    }

    public RespostaOperacao<ExameResponse> cancelarExame(Long usuarioId, Long exameId) {
        return executar(() -> {
            ExameResponse exame = executor.executar(new CancelarExameComando(exameService, eventos, usuarioId, exameId));
            return new Resultado<>("Exame de " + exame.dataExame() + " as " + exame.horario() + " cancelado.", exame);
        });
    }

    public RespostaOperacao<Void> desfazerUltimaOperacao(Long usuarioId) {
        return executar(() -> executor.desfazerUltimo(usuarioId)
                .map(comando -> new Resultado<Void>("Operacao desfeita: " + comando + ".", null))
                .orElseThrow(SemOperacaoParaDesfazerException::new));
    }

    public RespostaOperacao<ExameResponse> proximoExame(Long usuarioId) {
        return executar(() -> {
            AgendaDeExames agenda = new AgendaDeExames(exameService.listarDoUsuario(usuarioId));
            Iterador<ExameResponse> agendados = agenda.criarIteradorDeAgendados();
            while (agendados.temProximo()) {
                ExameResponse exame = agendados.proximo();
                if (!exame.dataExame().isBefore(LocalDate.now())) {
                    return new Resultado<>("Proximo exame em " + exame.dataExame() + " as " + exame.horario() + ".", exame);
                }
            }
            throw new SemExameAgendadoException();
        });
    }

    public String relatorioDeExames(Long usuarioId) {
        return relatorioExames.gerarRelatorio(usuarioId);
    }

    public String relatorioDeOngs(Long usuarioId) {
        return relatorioOngs.gerarRelatorio(usuarioId);
    }

    private <T> RespostaOperacao<T> executarComValidacao(Long usuarioId,
                                                        Function<UsuarioResponse, Resultado<T>> operacao) {
        return executar(() -> {
            UsuarioResponse usuario = usuarioService.buscarPorId(usuarioId);
            Optional<String> erro = primeiroErroDeValidacao(usuario);
            if (erro.isPresent()) {
                throw new DoadorInvalidoException(erro.get());
            }
            return operacao.apply(usuario);
        });
    }

    private <T> RespostaOperacao<T> executar(Supplier<Resultado<T>> operacao) {
        try {
            Resultado<T> resultado = operacao.get();
            return respostaSucesso.responder(resultado.mensagem(), resultado.dados());
        } catch (NegocioException exception) {
            return respostaAlerta.responder(exception.getMessage());
        }
    }

    private Optional<String> primeiroErroDeValidacao(UsuarioResponse usuario) {
        return validacoes.stream()
                .filter(validacao -> !validacao.validar(usuario))
                .map(ValidacaoDoadorStrategy::mensagemErro)
                .findFirst();
    }

    private record Resultado<T>(String mensagem, T dados) {
    }
}
