package com.rotavital.cadastro.negocio.aplicacao;

import com.rotavital.cadastro.negocio.dominio.Hemocentro;
import com.rotavital.cadastro.dados.HemocentroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Casos de uso do hemocentro. O comum a toda unidade vem de
 * {@link ServicoDeUnidade}; aqui fica o CNPJ.
 */
@Service
public class HemocentroServico extends ServicoDeUnidade<Hemocentro> {

    private final HemocentroRepository hemocentros;

    public HemocentroServico(HemocentroRepository hemocentros, List<VinculoComUnidade> vinculos) {
        super(hemocentros, "Hemocentro", "CNPJ", vinculos);
        this.hemocentros = hemocentros;
    }

    @Transactional
    public Hemocentro criar(HemocentroRequest dados) {
        return cadastrar(new Hemocentro(
                UUID.randomUUID().toString(),
                dados.nome(),
                dados.telefone(),
                MapeadorEndereco.paraDominio(dados.endereco()),
                dados.cnpj()));
    }

    @Transactional
    public Hemocentro atualizar(String id, HemocentroRequest dados) {
        return atualizarCadastro(id, dados.nome(), dados.telefone(),
                MapeadorEndereco.paraDominio(dados.endereco()), dados.cnpj());
    }

    @Override
    protected boolean registroEmUso(String cnpj) {
        return hemocentros.existsByCnpj(cnpj);
    }
}
