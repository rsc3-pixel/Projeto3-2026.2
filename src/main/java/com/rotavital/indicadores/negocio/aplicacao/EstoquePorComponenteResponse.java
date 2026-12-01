package com.rotavital.indicadores.negocio.aplicacao;

import com.rotavital.compartilhado.negocio.dominio.TipoHemocomponente;

public record EstoquePorComponenteResponse(
        TipoHemocomponente tipoHemocomponente,
        long quantidade,
        double percentual) {
}
