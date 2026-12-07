package com.hemolife.controller.api;

import com.hemolife.dto.UsuarioDetalheResponse;
import com.hemolife.dto.api.admin.NovoDoadorRequest;
import com.hemolife.model.PerfilUsuario;
import com.hemolife.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class ApiUsuarioController {
    private final UsuarioService usuarioService;

    public ApiUsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioDetalheResponse> listar() {
        return usuarioService.listarTodos();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDetalheResponse cadastrarDoador(@RequestBody NovoDoadorRequest dados) {
        return usuarioService.cadastrar(dados.nome(), dados.email(), dados.senha(), dados.tipoSanguineo(),
                PerfilUsuario.DOADOR.getValor(), dados.telefone(), dados.cidade());
    }
}
