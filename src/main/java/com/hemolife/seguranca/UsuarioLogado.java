package com.hemolife.seguranca;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.hemolife.model.Ong;
import com.hemolife.model.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.Serializable;
import java.util.List;
import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UsuarioLogado(
        Long id,
        String nome,
        String email,
        String perfil,
        @JsonProperty("tipo_sanguineo") String tipoSanguineo,
        String cnpj) implements Serializable {

    public static final String PERFIL_ONG = "ong";

    public static UsuarioLogado de(Usuario usuario) {
        return new UsuarioLogado(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getPerfil().getValor(), usuario.getTipoSanguineo(), null);
    }

    public static UsuarioLogado de(Ong ong) {
        return new UsuarioLogado(ong.getId(), ong.getNome(), ong.getEmail(), PERFIL_ONG, null, ong.getCnpj());
    }

    public List<GrantedAuthority> autoridades() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil.toUpperCase(Locale.ROOT)));
    }
}
