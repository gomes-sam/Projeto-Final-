package com.hemolife.dto.api;

import com.hemolife.dto.OngResponse;
import com.hemolife.dto.UnidadeResponse;

import java.util.List;

public record ExamesDoadorResponse(List<ExameView> exames, List<OngResponse> ongs, List<UnidadeResponse> unidades) {
}
