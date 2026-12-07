package com.hemolife.controller.api;

import com.hemolife.dto.ExameResponse;
import com.hemolife.dto.api.admin.NovoExameRequest;
import com.hemolife.facade.DoacaoFacade;
import com.hemolife.service.ExameService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/exames")
public class ApiExameController {
    private final ExameService exameService;
    private final DoacaoFacade facade;

    public ApiExameController(ExameService exameService, DoacaoFacade facade) {
        this.exameService = exameService;
        this.facade = facade;
    }

    @GetMapping
    public List<ExameResponse> listar() {
        return exameService.listarTodos();
    }

    @PostMapping
    public ResponseEntity<?> agendar(@RequestBody NovoExameRequest dados) {
        return RespostasApi.criado(facade.agendarExame(dados.usuarioId(), dados.ongId(), dados.unidadeId(),
                dados.dataExame(), dados.horario()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelar(@PathVariable Long id) {
        ExameResponse exame = exameService.buscarPorId(id);
        return RespostasApi.ok(facade.cancelarExame(exame.usuarioId(), id));
    }
}
