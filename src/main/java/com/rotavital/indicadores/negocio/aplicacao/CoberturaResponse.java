package com.rotavital.indicadores.negocio.aplicacao;

import com.rotavital.compartilhado.negocio.dominio.GrupoSanguineo;

public record CoberturaResponse(
        GrupoSanguineo grupoSanguineo,
        long disponivel,
        long demandado,
        Double coberturaPercentual,
        long deficit) {
}
