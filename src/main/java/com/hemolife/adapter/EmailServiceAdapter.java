package com.hemolife.adapter;

import com.hemolife.singleton.HemoLifeConfigCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class EmailServiceAdapter implements NotificadorAdapter {
    private final EmailServiceLegado emailLegado;

    @Autowired
    public EmailServiceAdapter() {
        this(new EmailServiceLegado());
    }

    public EmailServiceAdapter(EmailServiceLegado emailLegado) {
        this.emailLegado = Objects.requireNonNull(emailLegado);
    }

    @Override
    public void enviarNotificacao(String destinatario, String mensagem) {
        emailLegado.dispararEmail(destinatario, HemoLifeConfigCache.getInstancia().getRemetente(), mensagem);
    }
}
