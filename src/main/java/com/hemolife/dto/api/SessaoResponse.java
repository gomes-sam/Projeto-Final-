package com.hemolife.dto.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hemolife.seguranca.UsuarioLogado;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SessaoResponse(boolean authenticated, UsuarioLogado user) {
}
