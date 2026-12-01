package com.rotavital.estoque.negocio.aplicacao;

import com.rotavital.estoque.negocio.dominio.StatusBolsa;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusBolsaRequest(
        @NotNull(message = "status e obrigatorio")
        StatusBolsa status) {
}
