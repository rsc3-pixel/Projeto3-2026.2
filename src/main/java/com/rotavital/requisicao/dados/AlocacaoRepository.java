package com.rotavital.requisicao.dados;

import com.rotavital.requisicao.negocio.dominio.Alocacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlocacaoRepository extends JpaRepository<Alocacao, String> {

    boolean existsByBolsaCodigoRastreio(String codigoRastreio);
}
