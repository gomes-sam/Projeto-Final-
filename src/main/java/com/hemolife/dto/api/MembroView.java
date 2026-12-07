package com.hemolife.dto.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hemolife.dto.UsuarioResponse;

public record MembroView(Long id, String nome, String email, @JsonProperty("tipo_sanguineo") String tipoSanguineo) {
    public static MembroView de(UsuarioResponse usuario) {
        return new MembroView(usuario.id(), usuario.nome(), usuario.email(), usuario.tipoSanguineo());
    }
}
