package com.hemolife.config;

import com.hemolife.repository.UnidadeRepository;
import com.hemolife.service.UnidadeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "hemolife.dados-iniciais.unidades", havingValue = "true", matchIfMissing = true)
public class DadosIniciaisConfig {
    private static final Logger log = LoggerFactory.getLogger(DadosIniciaisConfig.class);

    @Bean
    public ApplicationRunner criarUnidadesIniciais(UnidadeRepository unidadeRepository, UnidadeService unidadeService) {
        return argumentos -> {
            if (unidadeRepository.count() > 0) {
                return;
            }
            unidadeService.criar("Unidade Central", "Nao informado", "Endereco a definir");
            unidadeService.criar("Unidade Norte", "Nao informado", "Endereco a definir");
            unidadeService.criar("Unidade Sul", "Nao informado", "Endereco a definir");
            log.info("Tabela de unidades estava vazia: 3 unidades iniciais foram criadas.");
        };
    }
}
