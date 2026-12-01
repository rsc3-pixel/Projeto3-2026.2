package com.rotavital.expedicao.negocio.aplicacao;

import com.rotavital.cadastro.negocio.aplicacao.VinculoComUnidade;
import com.rotavital.expedicao.dados.RotaRepository;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * A Expedição responde ao Cadastro se uma unidade é origem ou destino de
 * alguma rota. Um hemocentro só aparece como origem e um hospital só como
 * destino, então somar os dois vale para qualquer unidade.
 *
 * <p>{@code @Order(2)}: o Cadastro pergunta primeiro pelas bolsas e pelas
 * requisições, e só depois pelas rotas, como era antes da Parte 3.</p>
 */
@Component
@Order(2)
class VinculoRotasComUnidade implements VinculoComUnidade {

    private final RotaRepository rotas;

    VinculoRotasComUnidade(RotaRepository rotas) {
        this.rotas = rotas;
    }

    @Override
    public Optional<String> impedimentoParaRemover(String unidadeId) {
        return rotas.countByOrigemId(unidadeId) + rotas.countByDestinoId(unidadeId) > 0
                ? Optional.of("rotas vinculadas")
                : Optional.empty();
    }
}
