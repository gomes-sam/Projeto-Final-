package com.hemolife.factory;

import com.hemolife.dto.RespostaOperacao;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RespostaFactoryTest {

    @Test
    void cadaSubclasseCriaSeuTipoDeResposta() {
        RespostaFactory sucesso = new SucessoRespostaFactory();
        RespostaFactory alerta = new AlertaRespostaFactory();

        assertThat(sucesso.responder(" salvo ", 7)).isEqualTo(new RespostaOperacao<>(true, "Sucesso: salvo", 7));
        assertThat(alerta.<Integer>responder("atencao")).isEqualTo(new RespostaOperacao<Integer>(false, "Alerta: atencao", null));
        assertThat(alerta.responder("atencao", 7).dados()).isNull();
    }

    @Test
    void textoVazioEhRejeitadoAntesDoMetodoFabrica() {
        assertThatThrownBy(() -> new SucessoRespostaFactory().responder(" "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AlertaRespostaFactory().responder(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
