package com.rotavital.cadastro.negocio.aplicacao;

import com.rotavital.cadastro.negocio.dominio.Hospital;
import com.rotavital.cadastro.dados.HospitalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Casos de uso do hospital. O comum a toda unidade vem de
 * {@link ServicoDeUnidade}; aqui fica o CNES.
 */
@Service
public class HospitalServico extends ServicoDeUnidade<Hospital> {

    private final HospitalRepository hospitais;

    public HospitalServico(HospitalRepository hospitais, List<VinculoComUnidade> vinculos) {
        super(hospitais, "Hospital", "CNES", vinculos);
        this.hospitais = hospitais;
    }

    @Transactional
    public Hospital criar(HospitalRequest dados) {
        return cadastrar(new Hospital(
                UUID.randomUUID().toString(),
                dados.nome(),
                dados.telefone(),
                MapeadorEndereco.paraDominio(dados.endereco()),
                dados.cnes()));
    }

    @Transactional
    public Hospital atualizar(String id, HospitalRequest dados) {
        return atualizarCadastro(id, dados.nome(), dados.telefone(),
                MapeadorEndereco.paraDominio(dados.endereco()), dados.cnes());
    }

    @Override
    protected boolean registroEmUso(String cnes) {
        return hospitais.existsByCnes(cnes);
    }
}
