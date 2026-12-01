package com.rotavital.requisicao.dados;

import com.rotavital.requisicao.negocio.dominio.Requisicao;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RequisicaoRepository extends JpaRepository<Requisicao, String> {

    long countByHospitalId(String hospitalId);

    @Query("SELECT DISTINCT r FROM Requisicao r LEFT JOIN FETCH r.hospital LEFT JOIN FETCH r.itens")
    List<Requisicao> findAllComHospitalEItens();

    /** O pedido que tem a bolsa alocada em algum item, se houver (spec bolsa-descartada). */
    @Query("SELECT r FROM Requisicao r JOIN r.itens i JOIN i.alocacoes a WHERE a.bolsa.codigoRastreio = :codigo")
    Optional<Requisicao> findByBolsaAlocada(String codigo);
}
