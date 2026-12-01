package com.rotavital.indicadores.negocio.aplicacao;

import com.rotavital.compartilhado.negocio.dominio.GrupoSanguineo;

public record EstoquePorTipoResponse(
        GrupoSanguineo grupoSanguineo,
        long quantidade,
        double percentual) {
}
