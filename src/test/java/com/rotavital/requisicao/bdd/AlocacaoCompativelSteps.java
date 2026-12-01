package com.rotavital.requisicao.bdd;

import com.rotavital.cadastro.negocio.dominio.Hemocentro;
import com.rotavital.cadastro.negocio.dominio.Hospital;
import com.rotavital.compartilhado.negocio.dominio.GrupoSanguineo;
import com.rotavital.compartilhado.negocio.dominio.OperacaoInvalidaException;
import com.rotavital.compartilhado.negocio.dominio.TipoHemocomponente;
import com.rotavital.estoque.negocio.dominio.Bolsa;
import com.rotavital.estoque.negocio.dominio.StatusBolsa;
import com.rotavital.requisicao.negocio.dominio.ItemRequisicao;
import com.rotavital.requisicao.negocio.dominio.PrioridadeRequisicao;
import com.rotavital.requisicao.negocio.dominio.Requisicao;
import com.rotavital.requisicao.negocio.dominio.StatusRequisicao;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Passos do cenário "Alocar bolsa compatível" (história âncora da Parte 2).
 *
 * <p>Os passos exercitam o agregado {@link Requisicao} diretamente, sem
 * Spring e sem banco: a regra que o cenário descreve (invariantes I1 e I2)
 * mora no domínio, e o fluxo HTTP de ponta a ponta já tem os testes de
 * aceitação. A data é fixa para o cenário não depender do relógio.</p>
 *
 * <p>As anotações {@code Given/When/Then} só ligam o texto ao método; o
 * {@code .feature} continua escrito em português ({@code # language: pt}).</p>
 */
public class AlocacaoCompativelSteps {

    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 12, 1, 10, 0);
    private static final LocalDate HOJE = AGORA.toLocalDate();

    private final Map<String, Bolsa> bolsas = new HashMap<>();
    private Hemocentro hemocentro;
    private Requisicao requisicao;
    private String itemId;
    private OperacaoInvalidaException recusa;

    @Given("^uma requisição (\\w+) do hospital (\\w+)$")
    public void umaRequisicao(String prioridade, String hospitalId) {
        Hospital hospital = new Hospital(hospitalId, "Hospital " + hospitalId, "(81) 0000-0000", null, "0000000");
        hemocentro = new Hemocentro("HC01", "Hemope", "(81) 0000-0001", null, "00.000.000/0001-00");
        requisicao = new Requisicao("REQ-1", hospital, PrioridadeRequisicao.valueOf(prioridade),
                AGORA, AGORA.plusHours(12));
    }

    @Given("^um item de (\\d+) bolsas de (\\w+) para receptor (\\S+)$")
    public void umItem(int quantidade, String tipo, String receptor) {
        itemId = "I-1";
        requisicao.adicionarItem(new ItemRequisicao(itemId, TipoHemocomponente.valueOf(tipo),
                grupo(receptor), quantidade));
    }

    @Given("^uma bolsa \"([^\"]+)\" de (\\w+) (\\S+) disponível(?: no hemocentro \\w+)?, dentro da validade$")
    public void umaBolsaDentroDaValidade(String codigo, String tipo, String grupo) {
        bolsas.put(codigo, new Bolsa(codigo, TipoHemocomponente.valueOf(tipo), grupo(grupo), 450,
                HOJE.minusDays(1), hemocentro));
    }

    @Given("^uma bolsa \"([^\"]+)\" de (\\w+) (\\S+) cuja validade terminou ontem$")
    public void umaBolsaVencida(String codigo, String tipo, String grupo) {
        TipoHemocomponente componente = TipoHemocomponente.valueOf(tipo);
        LocalDate coletaQueVenceuOntem = HOJE.minusDays(componente.getValidadeDias() + 1L);
        bolsas.put(codigo, new Bolsa(codigo, componente, grupo(grupo), 450, coletaQueVenceuOntem, hemocentro));
    }

    @Given("^que o item já recebeu (\\d+) bolsas compatíveis$")
    public void itemJaAtendido(int quantidade) {
        for (int i = 1; i <= quantidade; i++) {
            Bolsa doadora = new Bolsa("PREVIA-" + i, TipoHemocomponente.CONCENTRADO_HEMACIAS,
                    GrupoSanguineo.O_NEG, 450, HOJE.minusDays(1), hemocentro);
            requisicao.alocar(itemId, doadora, AGORA);
        }
    }

    @Given("^que a técnica alocou a bolsa \"([^\"]+)\" ao item$")
    public void jaAlocou(String codigo) {
        requisicao.alocar(itemId, bolsas.get(codigo), AGORA);
    }

    /**
     * Spec bolsa-descartada. Aqui o passo faz no domínio o que o ouvinte
     * RetiraBolsaDescartadaDoPedido faz na aplicação: o Estoque descarta e a
     * Requisição retira. A ligação pelo evento tem teste próprio com Spring
     * (BolsaDescartadaEventoTest).
     */
    @When("^o hemocentro descartar a bolsa \"([^\"]+)\"$")
    public void descartar(String codigo) {
        bolsas.get(codigo).descartar();
        requisicao.retirarBolsaDescartada(codigo);
    }

    @Then("^o item não tem mais a bolsa \"([^\"]+)\" alocada$")
    public void semABolsa(String codigo) {
        assertThat(requisicao.item(itemId).getAlocacoes())
                .noneMatch(a -> a.getBolsa().getCodigoRastreio().equals(codigo));
    }

    @When("^a técnica alocar a bolsa \"([^\"]+)\" ao item$")
    public void alocar(String codigo) {
        try {
            requisicao.alocar(itemId, bolsas.get(codigo), AGORA);
        } catch (OperacaoInvalidaException e) {
            recusa = e;
        }
    }

    @Then("^a bolsa \"([^\"]+)\" (?:fica|continua) (\\w+)$")
    public void statusDaBolsa(String codigo, String status) {
        assertThat(bolsas.get(codigo).getStatus()).isEqualTo(StatusBolsa.valueOf(status));
    }

    @Then("^a requisição (?:fica|continua) (\\w+)$")
    public void statusDaRequisicao(String status) {
        assertThat(requisicao.getStatus()).isEqualTo(StatusRequisicao.valueOf(status));
    }

    @Then("^a alocação é recusada com a mensagem \"([^\"]+)\"$")
    public void recusada(String mensagem) {
        assertThat(recusa).as("a alocação deveria ter sido recusada").isNotNull();
        assertThat(recusa.getMessage()).startsWith(mensagem);
    }

    /** "O-" → O_NEG: o texto do cenário usa a notação do glossário, não o nome do enum. */
    private static GrupoSanguineo grupo(String descricao) {
        return Arrays.stream(GrupoSanguineo.values())
                .filter(g -> g.getDescricao().equals(descricao))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Grupo sanguíneo desconhecido: " + descricao));
    }
}
