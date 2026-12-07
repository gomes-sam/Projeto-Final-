package com.hemolife.controller;

import com.hemolife.dto.OngResponse;
import com.hemolife.dto.RespostaOperacao;
import com.hemolife.dto.UnidadeResponse;
import com.hemolife.dto.api.AgendamentoRequest;
import com.hemolife.dto.api.ApiResposta;
import com.hemolife.dto.api.ExameView;
import com.hemolife.dto.api.ExamesDoadorResponse;
import com.hemolife.dto.api.MinhasOngsResponse;
import com.hemolife.dto.api.OngsDoadorResponse;
import com.hemolife.facade.DoacaoFacade;
import com.hemolife.seguranca.UsuarioLogado;
import com.hemolife.service.ExameService;
import com.hemolife.service.InscricaoService;
import com.hemolife.service.OngService;
import com.hemolife.service.UnidadeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/usuarios")
public class DoadorController {
    private final DoacaoFacade facade;
    private final OngService ongService;
    private final InscricaoService inscricaoService;
    private final ExameService exameService;
    private final UnidadeService unidadeService;

    public DoadorController(DoacaoFacade facade, OngService ongService, InscricaoService inscricaoService,
                            ExameService exameService, UnidadeService unidadeService) {
        this.facade = facade;
        this.ongService = ongService;
        this.inscricaoService = inscricaoService;
        this.exameService = exameService;
        this.unidadeService = unidadeService;
    }

    @GetMapping("/ongs")
    public OngsDoadorResponse listarOngs(@AuthenticationPrincipal UsuarioLogado usuario) {
        List<Long> inscritas = inscricaoService.listarOngsDoUsuario(usuario.id()).stream()
                .map(OngResponse::id)
                .toList();
        return new OngsDoadorResponse(ongService.listar(), inscritas);
    }

    @PostMapping("/ongs/inscrever/{ongId}")
    public ResponseEntity<ApiResposta> inscrever(@AuthenticationPrincipal UsuarioLogado usuario,
                                                 @PathVariable Long ongId) {
        return responder(facade.inscreverDoador(usuario.id(), ongId));
    }

    @PostMapping("/ongs/cancelar/{ongId}")
    public ResponseEntity<ApiResposta> cancelarInscricao(@AuthenticationPrincipal UsuarioLogado usuario,
                                                         @PathVariable Long ongId) {
        return responder(facade.cancelarInscricao(usuario.id(), ongId));
    }

    @GetMapping("/minhas-ongs")
    public MinhasOngsResponse minhasOngs(@AuthenticationPrincipal UsuarioLogado usuario) {
        return new MinhasOngsResponse(inscricaoService.listarOngsDoUsuario(usuario.id()));
    }

    @GetMapping("/exames")
    public ExamesDoadorResponse listarExames(@AuthenticationPrincipal UsuarioLogado usuario) {
        Map<Long, OngResponse> todasOngs = ongService.listar().stream()
                .collect(Collectors.toMap(OngResponse::id, Function.identity()));
        List<UnidadeResponse> unidades = unidadeService.listar();
        Map<Long, UnidadeResponse> unidadesPorId = unidades.stream()
                .collect(Collectors.toMap(UnidadeResponse::id, Function.identity()));
        List<ExameView> exames = exameService.listarDoUsuario(usuario.id()).stream()
                .map(exame -> ExameView.de(exame, todasOngs.get(exame.ongId()), unidadesPorId.get(exame.unidadeId())))
                .toList();
        return new ExamesDoadorResponse(exames, inscricaoService.listarOngsDoUsuario(usuario.id()), unidades);
    }

    @PostMapping("/exames")
    public ResponseEntity<ApiResposta> agendarExame(@AuthenticationPrincipal UsuarioLogado usuario,
                                                    @RequestBody AgendamentoRequest dados) {
        RespostaOperacao<?> resposta = facade.agendarExame(usuario.id(), dados.ongId(), dados.unidadeId(),
                dados.dataExame(), dados.horario());
        return resposta.sucesso()
                ? ResponseEntity.status(HttpStatus.CREATED).body(ApiResposta.de(resposta))
                : responder(resposta);
    }

    @PostMapping("/exames/{exameId}/cancelar")
    public ResponseEntity<ApiResposta> cancelarExame(@AuthenticationPrincipal UsuarioLogado usuario,
                                                     @PathVariable Long exameId) {
        return responder(facade.cancelarExame(usuario.id(), exameId));
    }

    private static ResponseEntity<ApiResposta> responder(RespostaOperacao<?> resposta) {
        HttpStatus status = resposta.sucesso() ? HttpStatus.OK : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(ApiResposta.de(resposta));
    }
}
