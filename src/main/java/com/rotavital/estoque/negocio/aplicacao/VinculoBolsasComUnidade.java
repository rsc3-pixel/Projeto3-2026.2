package com.rotavital.estoque.negocio.aplicacao;

import com.rotavital.cadastro.negocio.aplicacao.VinculoComUnidade;
import com.rotavital.estoque.dados.BolsaRepository;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * O Estoque responde ao Cadastro se um hemocentro ainda tem bolsas. Apagar o
 * hemocentro perderia o rastro delas, e rastreabilidade é requisito do
 * domínio. A tabela de bolsas continua sendo lida só pelo Estoque.
 */
@Component
@Order(1)
class VinculoBolsasComUnidade implements VinculoComUnidade {

    private final BolsaRepository bolsas;

    VinculoBolsasComUnidade(BolsaRepository bolsas) {
        this.bolsas = bolsas;
    }

    @Override
    public Optional<String> impedimentoParaRemover(String unidadeId) {
        return bolsas.findByHemocentroOrigemId(unidadeId).isEmpty()
                ? Optional.empty()
                : Optional.of("bolsas cadastradas");
    }
}
