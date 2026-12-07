package com.hemolife.adapter;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class EmailServiceAdapterTest {

    @Test
    void traduzChamadaDoSistemaParaOServicoLegadoComRemetenteDoSingleton() {
        EmailServiceLegado legado = mock(EmailServiceLegado.class);
        NotificadorAdapter notificador = new EmailServiceAdapter(legado);

        notificador.enviarNotificacao("ana@example.test", "Ola");

        verify(legado).dispararEmail("ana@example.test", "HemoLife", "Ola");
    }
}
