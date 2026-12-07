package com.hemolife.controller;

import com.hemolife.dto.api.ApiResposta;
import com.hemolife.dto.api.CadastroOngRequest;
import com.hemolife.dto.api.LoginRequest;
import com.hemolife.dto.api.LoginResponse;
import com.hemolife.dto.api.MembroView;
import com.hemolife.dto.api.MembrosResponse;
import com.hemolife.seguranca.AutenticacaoService;
import com.hemolife.seguranca.SessaoAutenticada;
import com.hemolife.seguranca.UsuarioLogado;
import com.hemolife.service.InscricaoService;
import com.hemolife.service.OngService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ong")
public class OngController {
    private final OngService ongService;
    private final InscricaoService inscricaoService;
    private final AutenticacaoService autenticacaoService;
    private final SessaoAutenticada sessao;

    public OngController(OngService ongService, InscricaoService inscricaoService,
                         AutenticacaoService autenticacaoService, SessaoAutenticada sessao) {
        this.ongService = ongService;
        this.inscricaoService = inscricaoService;
        this.autenticacaoService = autenticacaoService;
        this.sessao = sessao;
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<ApiResposta> cadastrar(@RequestBody CadastroOngRequest dados) {
        ongService.cadastrar(dados.nome(), dados.email(), dados.senha(), dados.cnpj());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResposta.sucesso("Cadastro da ONG realizado com sucesso."));
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest dados, HttpServletRequest request,
                               HttpServletResponse response) {
        UsuarioLogado ong = autenticacaoService.autenticarOng(dados.email(), dados.senha());
        sessao.iniciar(ong, request, response);
        return new LoginResponse(true, ong);
    }

    @GetMapping("/membros")
    public MembrosResponse membros(@AuthenticationPrincipal UsuarioLogado ong) {
        return new MembrosResponse(inscricaoService.listarUsuariosDaOng(ong.id()).stream()
                .map(MembroView::de)
                .toList());
    }
}
