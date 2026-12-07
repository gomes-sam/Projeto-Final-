package com.hemolife.controller.api;

import com.hemolife.dto.UnidadeResponse;
import com.hemolife.dto.api.admin.NovaUnidadeRequest;
import com.hemolife.service.UnidadeService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/unidades")
public class ApiUnidadeController {
    private final UnidadeService unidadeService;

    public ApiUnidadeController(UnidadeService unidadeService) {
        this.unidadeService = unidadeService;
    }

    @GetMapping
    public List<UnidadeResponse> listar() {
        return unidadeService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UnidadeResponse cadastrar(@RequestBody NovaUnidadeRequest dados) {
        return unidadeService.criar(dados.nome(), dados.telefone(), dados.endereco());
    }
}
