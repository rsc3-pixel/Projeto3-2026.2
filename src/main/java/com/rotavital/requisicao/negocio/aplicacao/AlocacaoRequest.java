package com.rotavital.requisicao.negocio.aplicacao;

import jakarta.validation.constraints.NotNull;

public record AlocacaoRequest(
        @NotNull(message = "bolsaId e obrigatorio")
        String bolsaId) {
}
