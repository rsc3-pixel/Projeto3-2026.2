package com.rotavital.estoque.negocio.aplicacao;

import com.rotavital.estoque.negocio.dominio.Bolsa;

import java.util.List;

/**
 * Leitura pública do Estoque para outros contextos (U2 Parte 3). Indicadores
 * usa esta interface em vez de ler a tabela de bolsas.
 */
public interface ConsultaEstoque {

    /** Todas as bolsas, com o hemocentro de origem já carregado. */
    List<Bolsa> todasAsBolsas();
}
