package com.rotavital.estoque.negocio.aplicacao;

/**
 * Evento de domínio entre contextos (spec bolsa-descartada, U2 Parte 3): o
 * Estoque anuncia que uma bolsa saiu de circulação.
 *
 * <p>Carrega só o código de rastreio, a linguagem publicada entre os
 * contextos, e não a entidade: quem escuta decide o que fazer com o fato
 * usando os próprios dados. O Estoque não sabe quem escuta.</p>
 */
public record BolsaDescartada(String codigoRastreio) {
}
