package com.hemolife.controller;

import com.hemolife.dto.api.ApiResposta;
import com.hemolife.dto.api.CadastroUsuarioRequest;
import com.hemolife.dto.api.LoginRequest;
import com.hemolife.dto.api.LoginResponse;
import com.hemolife.dto.api.SessaoResponse;
import com.hemolife.model.PerfilUsuario;
import com.hemolife.seguranca.AutenticacaoService;
import com.hemolife.seguranca.SessaoAutenticada;
import com.hemolife.seguranca.UsuarioLogado;
import com.hemolife.service.UsuarioService;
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
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;
    private final AutenticacaoService autenticacaoService;
    private final SessaoAutenticada sessao;

    public UsuarioController(UsuarioService usuarioService, AutenticacaoService autenticacaoService,
                             SessaoAutenticada sessao) {
        this.usuarioService = usuarioService;
        this.autenticacaoService = autenticacaoService;
        this.sessao = sessao;
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<ApiResposta> cadastrar(@RequestBody CadastroUsuarioRequest dados) {
        if (dados.perfil() != null && PerfilUsuario.ADMIN.getValor().equalsIgnoreCase(dados.perfil().trim())) {
            autenticacaoService.validarCodigoAdmin(dados.codigoAdmin());
        }
        usuarioService.criar(dados.nome(), dados.email(), dados.senha(), dados.tipoSanguineo(), dados.perfil());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResposta.sucesso("Cadastro realizado com sucesso."));
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest dados, HttpServletRequest request,
                               HttpServletResponse response) {
        UsuarioLogado usuario = autenticacaoService.autenticarUsuario(dados.email(), dados.senha(), dados.perfil());
        sessao.iniciar(usuario, request, response);
        return new LoginResponse(true, usuario);
    }

    @GetMapping("/session")
    public SessaoResponse sessao(@AuthenticationPrincipal UsuarioLogado usuario) {
        return new SessaoResponse(usuario != null, usuario);
    }
}
