package com.hemolife.dto.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hemolife.dto.ExameResponse;
import com.hemolife.dto.OngResponse;
import com.hemolife.dto.UnidadeResponse;

import java.time.LocalDate;
import java.util.Locale;

public record ExameView(
        Long id,
        @JsonProperty("data_exame") LocalDate dataExame,
        String horario,
        String status,
        OngResumo ong,
        UnidadeResponse unidade) {

    public static ExameView de(ExameResponse exame, OngResponse ong, UnidadeResponse unidade) {
        return new ExameView(exame.id(), exame.dataExame(), exame.horario(),
                exame.status().name().toLowerCase(Locale.ROOT), OngResumo.de(ong, exame.ongId()), unidade);
    }

    public record OngResumo(Long id, String nome) {
        static OngResumo de(OngResponse ong, Long id) {
            return ong == null ? new OngResumo(id, "ONG " + id) : new OngResumo(ong.id(), ong.nome());
        }
    }
}
