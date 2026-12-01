package com.rotavital.paralelo;


public record ResultadoBenchmarkResponse(
        int tamanhoAmostra,
        String modo,
        int threads,
        double tempoMs,
        ResumoValidade resultado) {
}
