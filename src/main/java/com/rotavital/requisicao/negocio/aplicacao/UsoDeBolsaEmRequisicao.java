package com.rotavital.requisicao.negocio.aplicacao;

import com.rotavital.estoque.negocio.aplicacao.UsoDeBolsa;
import com.rotavital.requisicao.dados.AlocacaoRepository;
import org.springframework.stereotype.Component;

/** A Requisição responde ao Estoque se uma bolsa está alocada a algum item. */
@Component
class UsoDeBolsaEmRequisicao implements UsoDeBolsa {

    private final AlocacaoRepository alocacoes;

    UsoDeBolsaEmRequisicao(AlocacaoRepository alocacoes) {
        this.alocacoes = alocacoes;
    }

    @Override
    public boolean estaAlocada(String codigoRastreio) {
        return alocacoes.existsByBolsaCodigoRastreio(codigoRastreio);
    }
}
