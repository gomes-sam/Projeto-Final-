package com.hemolife.dto.api;

import com.hemolife.dto.OngResponse;

import java.util.List;

public record OngsDoadorResponse(List<OngResponse> ongs, List<Long> inscritas) {
}
