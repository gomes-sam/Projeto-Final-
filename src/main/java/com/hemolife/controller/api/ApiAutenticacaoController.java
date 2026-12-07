package com.hemolife.controller.api;

import com.hemolife.dto.UsuarioDetalheResponse;
import com.hemolife.seguranca.ContaUsuario;
import com.hemolife.service.UsuarioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class ApiAutenticacaoController {
    private final UsuarioService usuarioService;

    public ApiAutenticacaoController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/me")
    public UsuarioDetalheResponse usuarioAtual(@AuthenticationPrincipal ContaUsuario conta) {
        return usuarioService.buscarDetalhe(conta.getId());
    }
}
