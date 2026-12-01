package com.rotavital.requisicao.negocio.dominio;

/**
 * Quantidade de bolsas pedida num item da requisição (objeto de valor, U2
 * Parte 3). Imutável, igual por valor; não existe quantidade menor que 1.
 *
 * @param valor número de bolsas
 */
public record Quantidade(int valor) {

    public Quantidade {
        if (valor < 1) {
            throw new IllegalArgumentException(
                    "A quantidade de bolsas deve ser pelo menos 1, mas foi " + valor);
        }
    }
}
