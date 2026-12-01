package com.rotavital.requisicao.negocio.aplicacao;

import com.rotavital.cadastro.dados.HemocentroRepository;
import com.rotavital.cadastro.dados.HospitalRepository;
import com.rotavital.cadastro.negocio.dominio.Hemocentro;
import com.rotavital.cadastro.negocio.dominio.Hospital;
import com.rotavital.estoque.dados.BolsaRepository;
import com.rotavital.estoque.negocio.aplicacao.BolsaServico;
import com.rotavital.estoque.negocio.dominio.Bolsa;
import com.rotavital.estoque.negocio.dominio.StatusBolsa;
import com.rotavital.requisicao.dados.RequisicaoRepository;
import com.rotavital.requisicao.negocio.dominio.ItemRequisicao;
import com.rotavital.requisicao.negocio.dominio.PrioridadeRequisicao;
import com.rotavital.requisicao.negocio.dominio.Requisicao;
import com.rotavital.requisicao.negocio.dominio.StatusRequisicao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static com.rotavital.compartilhado.negocio.dominio.GrupoSanguineo.A_POS;
import static com.rotavital.compartilhado.negocio.dominio.GrupoSanguineo.O_NEG;
import static com.rotavital.compartilhado.negocio.dominio.TipoHemocomponente.CONCENTRADO_HEMACIAS;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Evento entre contextos (spec bolsa-descartada): o Estoque descarta e
 * publica {@code BolsaDescartada}; a Requisição escuta e retira a bolsa do
 * pedido. Teste com o Spring de verdade, porque o que se prova é a ligação
 * entre os dois contextos, e não a regra (que já tem teste unitário).
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BolsaDescartadaEventoTest {

    @Autowired private BolsaServico bolsaServico;
    @Autowired private RequisicaoServico requisicaoServico;
    @Autowired private HemocentroRepository hemocentros;
    @Autowired private HospitalRepository hospitais;
    @Autowired private BolsaRepository bolsas;
    @Autowired private RequisicaoRepository requisicoes;

    @Test
    @DisplayName("Dado uma bolsa alocada, quando o Estoque a descarta, entao a Requisicao a retira e volta a PENDENTE")
    void descarteNoEstoqueChegaNaRequisicao() {
        String sufixo = UUID.randomUUID().toString().substring(0, 8);
        Hemocentro hemocentro = hemocentros.save(
                new Hemocentro("HC-" + sufixo, "Hemocentro " + sufixo, "(81) 0000-0000", null, "CNPJ-" + sufixo));
        Hospital hospital = hospitais.save(
                new Hospital("HO-" + sufixo, "Hospital " + sufixo, "(81) 0000-0001", null, "CNES-" + sufixo));
        Bolsa bolsa = bolsas.save(new Bolsa("B-" + sufixo, CONCENTRADO_HEMACIAS, O_NEG, 450,
                LocalDate.now().minusDays(1), hemocentro));
        Requisicao requisicao = new Requisicao("REQ-" + sufixo, hospital, PrioridadeRequisicao.URGENTE,
                LocalDateTime.now(), LocalDateTime.now().plusHours(12));
        requisicao.adicionarItem(new ItemRequisicao("I-" + sufixo, CONCENTRADO_HEMACIAS, A_POS, 2));
        requisicoes.save(requisicao);
        requisicaoServico.alocar(requisicao.getId(), "I-" + sufixo, new AlocacaoRequest(bolsa.getCodigoRastreio()));
        assertThat(requisicaoServico.buscar(requisicao.getId()).getStatus())
                .isEqualTo(StatusRequisicao.PARCIALMENTE_ATENDIDA);

        bolsaServico.atualizarStatus(bolsa.getCodigoRastreio(), StatusBolsa.DESCARTADA);

        Requisicao depois = requisicaoServico.buscar(requisicao.getId());
        assertThat(depois.getStatus()).isEqualTo(StatusRequisicao.PENDENTE);
        assertThat(depois.item("I-" + sufixo).getAlocacoes()).isEmpty();
        assertThat(bolsaServico.buscar(bolsa.getCodigoRastreio()).getStatus()).isEqualTo(StatusBolsa.DESCARTADA);
    }

    @Test
    @DisplayName("Dado uma bolsa sem pedido, quando o Estoque a descarta, entao nada quebra")
    void descarteSemPedidoNaoQuebra() {
        String sufixo = UUID.randomUUID().toString().substring(0, 8);
        Hemocentro hemocentro = hemocentros.save(
                new Hemocentro("HC-" + sufixo, "Hemocentro " + sufixo, "(81) 0000-0000", null, "CNPJ-" + sufixo));
        Bolsa bolsa = bolsas.save(new Bolsa("B-" + sufixo, CONCENTRADO_HEMACIAS, O_NEG, 450,
                LocalDate.now().minusDays(1), hemocentro));

        bolsaServico.atualizarStatus(bolsa.getCodigoRastreio(), StatusBolsa.DESCARTADA);

        assertThat(bolsaServico.buscar(bolsa.getCodigoRastreio()).getStatus()).isEqualTo(StatusBolsa.DESCARTADA);
    }
}
