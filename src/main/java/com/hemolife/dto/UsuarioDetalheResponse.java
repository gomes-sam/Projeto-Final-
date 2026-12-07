package com.hemolife.dto;

import com.hemolife.model.PerfilUsuario;
import com.hemolife.model.Usuario;

public record UsuarioDetalheResponse(Long id, String nome, String email, String tipoSanguineo,
                                     PerfilUsuario perfil, String telefone, String cidade) {
    public static UsuarioDetalheResponse de(Usuario usuario) {
        return new UsuarioDetalheResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getTipoSanguineo(), usuario.getPerfil(), usuario.getTelefone(), usuario.getCidade());
    }
}
