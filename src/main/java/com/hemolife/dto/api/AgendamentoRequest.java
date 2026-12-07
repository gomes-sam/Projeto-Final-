package com.hemolife.dto.api;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

public record AgendamentoRequest(
        @JsonProperty("ong_id") Long ongId,
        @JsonProperty("unidade_id") Long unidadeId,
        @JsonProperty("data_exame") LocalDate dataExame,
        String horario) {
}
