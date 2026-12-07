package com.hemolife.dto.api;

import com.hemolife.seguranca.UsuarioLogado;

public record LoginResponse(boolean success, UsuarioLogado user) {
}
