package com.rotavital.requisicao.negocio.aplicacao;

import com.rotavital.estoque.negocio.aplicacao.BolsaDescartada;
import com.rotavital.requisicao.dados.RequisicaoRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * A Requisição escuta o Estoque (spec bolsa-descartada): quando uma bolsa
 * alocada é descartada, o pedido deixa de contá-la e volta a ter falta.
 *
 * <p>{@code @EventListener} síncrono, e não depois do commit: o descarte e a
 * retirada da alocação acontecem na mesma transação (regra 4 da spec). Se a
 * retirada falhar, o descarte também é desfeito.</p>
 */
@Component
class RetiraBolsaDescartadaDoPedido {

    private final RequisicaoRepository requisicoes;

    RetiraBolsaDescartadaDoPedido(RequisicaoRepository requisicoes) {
        this.requisicoes = requisicoes;
    }

    @EventListener
    void aoDescartar(BolsaDescartada evento) {
        requisicoes.findByBolsaAlocada(evento.codigoRastreio()).ifPresent(requisicao -> {
            requisicao.retirarBolsaDescartada(evento.codigoRastreio());
            requisicoes.save(requisicao);
        });
    }
}
