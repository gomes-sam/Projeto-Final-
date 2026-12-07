package com.hemolife.controller.api;

import com.hemolife.dto.OngResponse;
import com.hemolife.dto.api.admin.NovaOngRequest;
import com.hemolife.service.OngService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ongs")
public class ApiOngController {
    private final OngService ongService;

    public ApiOngController(OngService ongService) {
        this.ongService = ongService;
    }

    @GetMapping
    public List<OngResponse> listar() {
        return ongService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OngResponse cadastrar(@RequestBody NovaOngRequest dados) {
        return ongService.cadastrar(dados.nome(), dados.email(), dados.senha(), dados.cnpj());
    }
}
