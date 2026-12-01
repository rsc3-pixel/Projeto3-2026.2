package com.rotavital.estoque.negocio.dominio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.rotavital.compartilhado.negocio.dominio.TipoHemocomponente.CONCENTRADO_HEMACIAS;
import static com.rotavital.compartilhado.negocio.dominio.TipoHemocomponente.CONCENTRADO_PLAQUETAS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Validade como objeto de valor (U2 Parte 3): imutável, igual por valor e
 * impossível de criar inválida. Sem banco e sem Spring.
 */
@DisplayName("Validade")
class ValidadeTest {

    private static final LocalDate COLETA = LocalDate.of(2026, 12, 1);

    @Test
    @DisplayName("Dado uma coleta de hemácias, quando calcular a validade, então vence 42 dias depois")
    void hemaciasVencemEm42Dias() {
        Validade validade = Validade.aPartirDaColeta(COLETA, CONCENTRADO_HEMACIAS);

        assertThat(validade.coleta()).isEqualTo(COLETA);
        assertThat(validade.vencimento()).isEqualTo(COLETA.plusDays(42));
    }

    @Test
    @DisplayName("Dado plaquetas, então vencem em 5 dias: o prazo vem do hemocomponente")
    void plaquetasVencemEm5Dias() {
        assertThat(Validade.aPartirDaColeta(COLETA, CONCENTRADO_PLAQUETAS).vencimento())
                .isEqualTo(COLETA.plusDays(5));
    }

    @Test
    @DisplayName("Dado o último dia de validade, então ainda não venceu; no dia seguinte, venceu")
    void ultimoDiaAindaVale() {
        Validade validade = new Validade(COLETA, COLETA.plusDays(5));

        assertThat(validade.venceuEm(COLETA.plusDays(5))).isFalse();
        assertThat(validade.venceuEm(COLETA.plusDays(6))).isTrue();
    }

    @Test
    @DisplayName("Dado uma data de referência, então informa os dias que faltam (negativo se já venceu)")
    void diasRestantes() {
        Validade validade = new Validade(COLETA, COLETA.plusDays(10));

        assertThat(validade.diasRestantes(COLETA.plusDays(3))).isEqualTo(7);
        assertThat(validade.diasRestantes(COLETA.plusDays(12))).isEqualTo(-2);
    }

    @Test
    @DisplayName("Dado vencimento antes da coleta, quando criar, então recusa: a validade seria impossível")
    void recusaVencimentoAntesDaColeta() {
        assertThatThrownBy(() -> new Validade(COLETA, COLETA.minusDays(1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("antes da coleta");
    }

    @Test
    @DisplayName("Dado coleta ou vencimento ausente, quando criar, então recusa")
    void recusaDatasAusentes() {
        assertThatThrownBy(() -> new Validade(null, COLETA)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Validade(COLETA, null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Dado duas validades com as mesmas datas, então são iguais: objeto de valor não tem identidade")
    void igualdadePorValor() {
        assertThat(new Validade(COLETA, COLETA.plusDays(5)))
                .isEqualTo(new Validade(COLETA, COLETA.plusDays(5)))
                .hasSameHashCodeAs(new Validade(COLETA, COLETA.plusDays(5)));
    }
}
