package com.hemolife.dto.api.admin;

import java.time.LocalDate;

public record NovoExameRequest(Long usuarioId, Long ongId, Long unidadeId, LocalDate dataExame, String horario) {
}
