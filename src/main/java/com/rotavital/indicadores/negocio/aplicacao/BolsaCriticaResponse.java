package com.rotavital.indicadores.negocio.aplicacao;

import com.rotavital.estoque.negocio.aplicacao.BolsaResponse;

import java.util.List;

public record BolsaCriticaResponse(
        int limiteDias,
        long quantidade,
        double percentualDoEstoqueValido,
        List<BolsaResponse> bolsas) {
}
