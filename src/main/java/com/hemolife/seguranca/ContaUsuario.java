package com.hemolife.seguranca;

import com.hemolife.model.PerfilUsuario;
import com.hemolife.model.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public final class ContaUsuario implements UserDetails {
    private final Long id;
    private final String email;
    private final String senha;
    private final PerfilUsuario perfil;

    private ContaUsuario(Long id, String email, String senha, PerfilUsuario perfil) {
        this.id = id;
        this.email = email;
        this.senha = senha;
        this.perfil = perfil;
    }

    public static ContaUsuario de(Usuario usuario) {
        return new ContaUsuario(usuario.getId(), usuario.getEmail(), usuario.getSenha(), usuario.getPerfil());
    }

    public Long getId() {
        return id;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil.name()));
    }

    @Override
    public String getPassword() {
        return senha;
    }

    @Override
    public String getUsername() {
        return email;
    }
}
