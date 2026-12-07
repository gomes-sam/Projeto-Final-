package com.hemolife.singleton;

import com.hemolife.database.DatabaseManager;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class HemoLifeConfigCacheTest {

    @Test
    void sempreDevolveAMesmaInstancia() {
        assertThat(HemoLifeConfigCache.getInstancia()).isSameAs(HemoLifeConfigCache.getInstancia());
        assertThat(DatabaseManager.getInstance()).isSameAs(DatabaseManager.getInstance());
    }

    @Test
    void construtorEhPrivado() throws Exception {
        assertThat(Modifier.isPrivate(HemoLifeConfigCache.class.getDeclaredConstructor().getModifiers())).isTrue();
    }

    @Test
    void acessoConcorrenteCriaUmaUnicaInstancia() {
        Set<HemoLifeConfigCache> instancias = ConcurrentHashMap.newKeySet();
        IntStream.range(0, 50).parallel().forEach(i -> instancias.add(HemoLifeConfigCache.getInstancia()));
        assertThat(instancias).hasSize(1);
    }

    @Test
    void guardaConfiguracaoDoSistema() {
        assertThat(HemoLifeConfigCache.getInstancia().getAmbiente()).isEqualTo("PRODUCAO");
        assertThat(HemoLifeConfigCache.getInstancia().getRemetente()).isEqualTo("HemoLife");
    }
}
