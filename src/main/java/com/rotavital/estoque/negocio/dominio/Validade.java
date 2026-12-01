package com.rotavital.estoque.negocio.dominio;

import com.rotavital.compartilhado.negocio.dominio.TipoHemocomponente;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Validade de uma bolsa: da coleta ao vencimento (objeto de valor, U2 Parte 3).
 *
 * <p>Imutável e igual por valor: duas validades com as mesmas datas são a
 * mesma validade. O construtor recusa o que seria impossível, então uma
 * {@code Validade} que existe é sempre coerente.</p>
 *
 * @param coleta     dia da coleta
 * @param vencimento último dia em que a bolsa ainda pode ser usada
 */
public record Validade(LocalDate coleta, LocalDate vencimento) {

    public Validade {
        if (coleta == null || vencimento == null) {
            throw new IllegalArgumentException("Coleta e vencimento são obrigatórios");
        }
        if (vencimento.isBefore(coleta)) {
            throw new IllegalArgumentException(
                    "O vencimento (" + vencimento + ") não pode ser antes da coleta (" + coleta + ")");
        }
    }

    /** O prazo vem do hemocomponente: 42 dias para hemácias, 5 para plaquetas. */
    public static Validade aPartirDaColeta(LocalDate coleta, TipoHemocomponente tipo) {
        if (coleta == null || tipo == null) {
            throw new IllegalArgumentException("Coleta e hemocomponente são obrigatórios");
        }
        return new Validade(coleta, coleta.plusDays(tipo.getValidadeDias()));
    }

    /** Vence no dia seguinte ao vencimento: o último dia ainda vale. */
    public boolean venceuEm(LocalDate dataReferencia) {
        return dataReferencia.isAfter(vencimento);
    }

    /** Dias até o vencimento, contados da data de referência; negativo se já venceu. */
    public long diasRestantes(LocalDate dataReferencia) {
        return ChronoUnit.DAYS.between(dataReferencia, vencimento);
    }
}
