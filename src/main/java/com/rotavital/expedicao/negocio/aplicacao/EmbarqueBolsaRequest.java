package com.rotavital.expedicao.negocio.aplicacao;

import jakarta.validation.constraints.NotNull;

public record EmbarqueBolsaRequest(
        @NotNull(message = "bolsaId e obrigatorio")
        String bolsaId) {
}
