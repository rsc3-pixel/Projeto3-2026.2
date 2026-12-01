package com.rotavital.cadastro.negocio.aplicacao;

import com.rotavital.cadastro.negocio.dominio.Endereco;
import com.rotavital.cadastro.negocio.dominio.Local;
import com.rotavital.compartilhado.negocio.dominio.OperacaoInvalidaException;
import com.rotavital.compartilhado.negocio.dominio.RecursoNaoEncontradoException;
import com.rotavital.cadastro.dados.UnidadeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Casos de uso comuns a qualquer unidade da rede (PI3-247).
 *
 * <p>HemocentroServico e HospitalServico eram cerca de 90% o mesmo codigo,
 * com o nome trocado. O que e igual mora aqui, escrito uma vez: listar com
 * filtro de endereco, buscar com 404, garantir registro oficial unico e o
 * esqueleto da remocao. Cada subclasse declara so o que e dela: como saber se
 * o registro esta em uso.</p>
 *
 * <p>O que impede a remocao nao e decidido aqui: cada contexto dono de um
 * vinculo (bolsas, requisicoes, rotas) responde por {@link VinculoComUnidade}.
 * Assim o cadastro nao le tabela de outro contexto (U2 Parte 3).</p>
 *
 * <p>E um Template Method: os metodos publicos fixam a ordem dos passos, e os
 * abstratos sao os pontos que variam.</p>
 */
public abstract class ServicoDeUnidade<T extends Local> {

    private final UnidadeRepository<T> unidades;
    private final String recurso;
    private final String nomeDoRegistro;
    private final List<VinculoComUnidade> vinculos;

    /**
     * @param recurso        nome da unidade nas mensagens, ex.: "Hemocentro"
     * @param nomeDoRegistro nome do registro oficial, ex.: "CNPJ"
     * @param vinculos       os contextos que podem impedir a remocao, na
     *                       ordem de {@code @Order}
     */
    protected ServicoDeUnidade(UnidadeRepository<T> unidades, String recurso, String nomeDoRegistro,
                               List<VinculoComUnidade> vinculos) {
        this.unidades = unidades;
        this.recurso = recurso;
        this.nomeDoRegistro = nomeDoRegistro;
        this.vinculos = vinculos;
    }

    @Transactional(readOnly = true)
    public List<T> listar(String cidade, String uf) {
        if (cidade != null && uf != null) {
            return unidades.findByEnderecoCidadeIgnoreCaseAndEnderecoEstadoIgnoreCase(cidade, uf);
        }
        if (cidade != null) {
            return unidades.findByEnderecoCidadeIgnoreCase(cidade);
        }
        if (uf != null) {
            return unidades.findByEnderecoEstadoIgnoreCase(uf);
        }
        return unidades.findAll();
    }

    @Transactional(readOnly = true)
    public T buscar(String id) {
        return unidades.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(recurso, id));
    }

    /**
     * Remove a unidade, mas so se ela nao deixar orfaos: rastreabilidade e
     * requisito do dominio. Cada contexto dono de um vinculo responde por si.
     */
    @Transactional
    public void remover(String id) {
        T unidade = buscar(id);
        for (VinculoComUnidade vinculo : vinculos) {
            Optional<String> impedimento = vinculo.impedimentoParaRemover(id);
            if (impedimento.isPresent()) {
                throw new OperacaoInvalidaException(
                        recurso + " possui " + impedimento.get() + " e nao pode ser removido");
            }
        }
        unidades.delete(unidade);
    }

    /** Grava uma unidade nova, recusando registro oficial ja usado. */
    protected T cadastrar(T nova) {
        exigirRegistroLivre(nova.getRegistro());
        return unidades.save(nova);
    }

    /** Atualiza o cadastro; o registro so e conferido se mudou. */
    protected T atualizarCadastro(String id, String nome, String telefone,
                                  Endereco endereco, String registro) {
        T unidade = buscar(id);
        if (!unidade.getRegistro().equals(registro)) {
            exigirRegistroLivre(registro);
        }
        unidade.atualizarCadastro(nome, telefone, endereco, registro);
        return unidades.save(unidade);
    }

    private void exigirRegistroLivre(String registro) {
        if (registroEmUso(registro)) {
            throw new OperacaoInvalidaException("Ja existe " + recurso.toLowerCase()
                    + " com o " + nomeDoRegistro + " " + registro);
        }
    }

    protected abstract boolean registroEmUso(String registro);
}
