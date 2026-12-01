package com.rotavital.requisicao.negocio.aplicacao;

import com.rotavital.requisicao.negocio.dominio.Requisicao;

import java.util.List;

/**
 * Leitura pública da Requisição para outros contextos (U2 Parte 3).
 * Indicadores usa esta interface em vez de ler a tabela de requisições.
 */
public interface ConsultaRequisicoes {

    /** Todas as requisições, com o hospital e os itens já carregados. */
    List<Requisicao> todasAsRequisicoes();
}
