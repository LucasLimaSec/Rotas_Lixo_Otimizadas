package com.projeto.rotas.service;

import java.util.List;

public record ResultadoDijkstra(
        List<Long> caminho,
        double distanciaTotalMetros,
        int tempoTotalSegundos
) {
    public static ResultadoDijkstra vazio() {
        return new ResultadoDijkstra(List.of(), 0.0, 0);
    }

    public boolean encontrouCaminho() {
        return !caminho.isEmpty();
    }
}
