package com.hemolife.controller;

import com.hemolife.dto.OngResponse;
import com.hemolife.dto.api.ApiResposta;
import com.hemolife.dto.api.AtualizacaoOngRequest;
import com.hemolife.dto.api.CadastroOngRequest;
import com.hemolife.service.OngService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/usuarios/admin/ongs")
public class AdminOngController {
    private final OngService ongService;

    public AdminOngController(OngService ongService) {
        this.ongService = ongService;
    }

    @GetMapping
    public List<OngResponse> listar() {
        return ongService.listar();
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<ApiResposta> cadastrar(@RequestBody CadastroOngRequest dados) {
        ongService.cadastrar(dados.nome(), dados.email(), dados.senha(), dados.cnpj());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResposta.sucesso("ONG cadastrada com sucesso."));
    }

    @GetMapping("/{id}")
    public OngResponse buscar(@PathVariable Long id) {
        return ongService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ApiResposta atualizar(@PathVariable Long id, @RequestBody AtualizacaoOngRequest dados) {
        ongService.atualizar(id, dados.nome(), dados.email(), dados.cnpj());
        return ApiResposta.sucesso("ONG atualizada com sucesso.");
    }

    @DeleteMapping("/{id}")
    public ApiResposta excluir(@PathVariable Long id) {
        ongService.deletar(id);
        return ApiResposta.sucesso("ONG removida com sucesso.");
    }
}
