package com.hemolife.seguranca;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

@Component
public class SessaoAutenticada {
    private final SecurityContextRepository repositorio;

    public SessaoAutenticada(SecurityContextRepository repositorio) {
        this.repositorio = repositorio;
    }

    public void iniciar(UsuarioLogado usuario, HttpServletRequest request, HttpServletResponse response) {
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                usuario, null, usuario.autoridades()));
        SecurityContextHolder.setContext(contexto);
        repositorio.saveContext(contexto, request, response);
    }
}
