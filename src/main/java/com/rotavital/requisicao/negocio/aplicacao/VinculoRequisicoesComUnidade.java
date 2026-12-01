package com.rotavital.requisicao.negocio.aplicacao;

import com.rotavital.cadastro.negocio.aplicacao.VinculoComUnidade;
import com.rotavital.requisicao.dados.RequisicaoRepository;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * A Requisição responde ao Cadastro se um hospital ainda tem pedidos. Apagar
 * o hospital perderia o histórico de atendimento.
 */
@Component
@Order(1)
class VinculoRequisicoesComUnidade implements VinculoComUnidade {

    private final RequisicaoRepository requisicoes;

    VinculoRequisicoesComUnidade(RequisicaoRepository requisicoes) {
        this.requisicoes = requisicoes;
    }

    @Override
    public Optional<String> impedimentoParaRemover(String unidadeId) {
        return requisicoes.countByHospitalId(unidadeId) > 0
                ? Optional.of("requisicoes cadastradas")
                : Optional.empty();
    }
}
