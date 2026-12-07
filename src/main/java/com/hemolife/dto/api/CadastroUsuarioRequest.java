package com.hemolife.dto.api;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CadastroUsuarioRequest(
        String nome,
        String email,
        String senha,
        String perfil,
        @JsonProperty("tipo_sanguineo") String tipoSanguineo,
        @JsonProperty("codigo_admin") String codigoAdmin) {
}
