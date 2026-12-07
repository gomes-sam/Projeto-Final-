package com.hemolife.adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EmailServiceLegado {
    private static final Logger log = LoggerFactory.getLogger(EmailServiceLegado.class);

    public void dispararEmail(String para, String remetente, String texto) {
        log.info("E-mail de {} para {}: {}", remetente, para, texto);
    }
}
