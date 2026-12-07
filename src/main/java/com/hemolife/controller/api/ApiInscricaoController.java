package com.hemolife.controller.api;

import com.hemolife.dto.InscricaoResponse;
import com.hemolife.dto.api.admin.NovaInscricaoRequest;
import com.hemolife.facade.DoacaoFacade;
import com.hemolife.service.InscricaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inscricoes")
public class ApiInscricaoController {
    private final InscricaoService inscricaoService;
    private final DoacaoFacade facade;

    public ApiInscricaoController(InscricaoService inscricaoService, DoacaoFacade facade) {
        this.inscricaoService = inscricaoService;
        this.facade = facade;
    }

    @GetMapping
    public List<InscricaoResponse> listar() {
        return inscricaoService.listarTodas();
    }

    @PostMapping
    public ResponseEntity<?> inscrever(@RequestBody NovaInscricaoRequest dados) {
        return RespostasApi.criado(facade.inscreverDoador(dados.usuarioId(), dados.ongId()));
    }
}
