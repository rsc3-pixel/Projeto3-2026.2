package com.rotavital.expedicao.dados;

import com.rotavital.expedicao.negocio.dominio.Rota;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RotaRepository extends JpaRepository<Rota, String> {

    long countByOrigemId(String hemocentroId);

    long countByDestinoId(String hospitalId);
}
