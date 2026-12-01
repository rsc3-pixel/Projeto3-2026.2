package com.rotavital.estoque.negocio.aplicacao;

/**
 * Interface pública do Estoque para saber se uma bolsa está comprometida com
 * um pedido antes de removê-la (U2 Parte 3).
 *
 * <p>Quem sabe disso é a Requisição, dona das alocações. Ela implementa esta
 * interface; o Estoque pergunta sem ler a tabela de alocações e sem depender
 * do serviço de requisição, que por sua vez depende do Estoque.</p>
 */
public interface UsoDeBolsa {

    boolean estaAlocada(String codigoRastreio);
}
