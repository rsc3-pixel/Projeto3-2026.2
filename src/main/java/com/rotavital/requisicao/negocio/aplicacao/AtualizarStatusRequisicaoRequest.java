package com.rotavital.requisicao.negocio.aplicacao;

import com.rotavital.requisicao.negocio.dominio.StatusRequisicao;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequisicaoRequest(
        @NotNull(message = "status e obrigatorio")
        StatusRequisicao status) {
}
