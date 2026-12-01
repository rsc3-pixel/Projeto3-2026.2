package com.rotavital.expedicao.negocio.aplicacao;

import com.rotavital.expedicao.negocio.dominio.StatusRota;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AtualizarStatusRotaRequest(
        @NotNull(message = "status e obrigatorio")
        StatusRota status,

        LocalDateTime saidaReal,
        LocalDateTime chegadaReal) {
}
