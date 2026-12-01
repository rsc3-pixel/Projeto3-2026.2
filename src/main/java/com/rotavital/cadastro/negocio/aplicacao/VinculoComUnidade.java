package com.rotavital.cadastro.negocio.aplicacao;

import java.util.Optional;

/**
 * Interface pública do Cadastro da Rede para saber se uma unidade pode ser
 * removida (U2 Parte 3).
 *
 * <p>O cadastro não lê as tabelas de bolsas, requisições ou rotas: quem é dono
 * de cada uma implementa esta interface e responde por ela. A dependência
 * aponta dos outros contextos para o cadastro, e não o contrário, o que evita
 * o ciclo cadastro → estoque → cadastro (o estoque já depende do cadastro para
 * achar o hemocentro de origem da bolsa).</p>
 */
public interface VinculoComUnidade {

    /**
     * O que impede remover a unidade, em poucas palavras ("bolsas
     * cadastradas"), ou vazio se nada impede.
     */
    Optional<String> impedimentoParaRemover(String unidadeId);
}
