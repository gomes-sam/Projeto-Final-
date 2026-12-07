package com.hemolife.dto.api.admin;

public record NovoDoadorRequest(String nome, String email, String senha, String tipoSanguineo,
                                String telefone, String cidade) {
}
