package com.rotavital.estoque.negocio.aplicacao;

import com.rotavital.estoque.negocio.dominio.Bolsa;
import com.rotavital.compartilhado.negocio.dominio.GrupoSanguineo;
import com.rotavital.estoque.negocio.dominio.StatusBolsa;
import com.rotavital.compartilhado.negocio.dominio.TipoHemocomponente;

import java.time.LocalDate;

public record BolsaResponse(
        String id,
        String hemocentroId,
        TipoHemocomponente tipoHemocomponente,
        GrupoSanguineo grupoSanguineo,
        int volumeMl,
        LocalDate dataColeta,
        LocalDate dataValidade,
        StatusBolsa status) {

    public static BolsaResponse de(Bolsa bolsa) {
        return new BolsaResponse(
                bolsa.getCodigoRastreio(),
                bolsa.getHemocentroOrigem() == null ? null : bolsa.getHemocentroOrigem().getId(),
                bolsa.getTipo(),
                bolsa.getGrupoSanguineo(),
                bolsa.getVolumeMl(),
                bolsa.getDataColeta(),
                bolsa.getDataValidade(),
                bolsa.getStatus());
    }
}
