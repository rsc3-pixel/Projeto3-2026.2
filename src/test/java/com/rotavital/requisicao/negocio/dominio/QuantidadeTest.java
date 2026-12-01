package com.rotavital.requisicao.negocio.dominio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.rotavital.compartilhado.negocio.dominio.GrupoSanguineo.A_POS;
import static com.rotavital.compartilhado.negocio.dominio.TipoHemocomponente.CONCENTRADO_HEMACIAS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Quantidade de bolsas pedida num item (objeto de valor, U2 Parte 3). Sem
 * banco e sem Spring.
 */
@DisplayName("Quantidade")
class QuantidadeTest {

    @Test
    @DisplayName("Dado um pedido de 2 bolsas, então a quantidade vale 2")
    void guardaOValor() {
        assertThat(new Quantidade(2).valor()).isEqualTo(2);
    }

    @Test
    @DisplayName("Dado zero ou menos, quando criar, então recusa: item precisa pedir ao menos uma bolsa")
    void recusaZeroENegativo() {
        assertThatThrownBy(() -> new Quantidade(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pelo menos 1");
        assertThatThrownBy(() -> new Quantidade(-3)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Dado duas quantidades iguais, então são o mesmo valor")
    void igualdadePorValor() {
        assertThat(new Quantidade(3)).isEqualTo(new Quantidade(3)).hasSameHashCodeAs(new Quantidade(3));
    }

    @Test
    @DisplayName("Dado um item pedindo zero bolsas, quando criar, então o domínio recusa sem depender da API")
    void itemRecusaQuantidadeZero() {
        assertThatThrownBy(() -> new ItemRequisicao("I-1", CONCENTRADO_HEMACIAS, A_POS, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
