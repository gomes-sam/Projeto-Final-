package com.hemolife.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityConfigCsrfTest {

    @Test
    void requisicoesDeLeituraNaoPrecisamDeToken() {
        assertThat(SecurityConfig.exigeTokenCsrf(requisicao("GET", null))).isFalse();
        assertThat(SecurityConfig.exigeTokenCsrf(requisicao("OPTIONS", null))).isFalse();
    }

    @Test
    void jsonNaoPrecisaDeTokenPorqueOutroSiteNaoConsegueEnviarSemCors() {
        assertThat(SecurityConfig.exigeTokenCsrf(requisicao("POST", "application/json"))).isFalse();
        assertThat(SecurityConfig.exigeTokenCsrf(requisicao("DELETE", "application/json;charset=UTF-8"))).isFalse();
    }

    @Test
    void formularioTextoOuSemTipoPrecisamDeToken() {
        assertThat(SecurityConfig.exigeTokenCsrf(requisicao("POST", "application/x-www-form-urlencoded"))).isTrue();
        assertThat(SecurityConfig.exigeTokenCsrf(requisicao("POST", "multipart/form-data"))).isTrue();
        assertThat(SecurityConfig.exigeTokenCsrf(requisicao("POST", "text/plain"))).isTrue();
        assertThat(SecurityConfig.exigeTokenCsrf(requisicao("POST", "application/*"))).isTrue();
        assertThat(SecurityConfig.exigeTokenCsrf(requisicao("POST", null))).isTrue();
        assertThat(SecurityConfig.exigeTokenCsrf(requisicao("PUT", "invalido"))).isTrue();
    }

    private static MockHttpServletRequest requisicao(String metodo, String tipo) {
        MockHttpServletRequest request = new MockHttpServletRequest(metodo, "/usuarios/login");
        if (tipo != null) {
            request.setContentType(tipo);
        }
        return request;
    }
}
