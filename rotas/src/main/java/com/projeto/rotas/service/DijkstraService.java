package com.projeto.rotas.service;

import com.projeto.rotas.service.GrafoService.Aresta;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DijkstraService {

    /**
     * Calcula o menor caminho entre dois pontos usando Dijkstra.
     *
     * @param grafo    representação como lista de adjacência
     * @param origemId id do ponto de partida
     * @param destinoId id do ponto de chegada
     * @return caminho ordenado + distância + tempo; vazio se não houver caminho
     */
    public ResultadoDijkstra calcularMenorCaminho(
            Map<Long, List<Aresta>> grafo,
            Long origemId,
            Long destinoId) {

        if (origemId == null || destinoId == null) {
            throw new IllegalArgumentException("Origem e destino não podem ser nulos");
        }
        if (origemId.equals(destinoId)) {
            return new ResultadoDijkstra(List.of(origemId), 0.0, 0);
        }
        if (!grafo.containsKey(origemId)) {
            return ResultadoDijkstra.vazio();
        }

        Map<Long, Double> distancias = new HashMap<>();
        Map<Long, Integer> tempos = new HashMap<>();
        Map<Long, Long> predecessores = new HashMap<>();
        Set<Long> visitados = new HashSet<>();

        distancias.put(origemId, 0.0);
        tempos.put(origemId, 0);

        // fila de prioridade ordenada pela menor distância acumulada
        PriorityQueue<NoFila> fila = new PriorityQueue<>(
                Comparator.comparingDouble(NoFila::distancia));
        fila.offer(new NoFila(origemId, 0.0));

        while (!fila.isEmpty()) {
            NoFila atual = fila.poll();
            Long atualId = atual.id();

            if (visitados.contains(atualId)) {
                continue;
            }
            visitados.add(atualId);

            if (atualId.equals(destinoId)) {
                break;
            }

            List<Aresta> vizinhos = grafo.getOrDefault(atualId, List.of());
            for (Aresta aresta : vizinhos) {
                if (visitados.contains(aresta.destinoId())) {
                    continue;
                }
                double novaDistancia = distancias.get(atualId) + aresta.pesoMetros();
                int novoTempo = tempos.get(atualId) + aresta.tempoSegundos();

                Double distanciaAtual = distancias.get(aresta.destinoId());
                if (distanciaAtual == null || novaDistancia < distanciaAtual) {
                    distancias.put(aresta.destinoId(), novaDistancia);
                    tempos.put(aresta.destinoId(), novoTempo);
                    predecessores.put(aresta.destinoId(), atualId);
                    fila.offer(new NoFila(aresta.destinoId(), novaDistancia));
                }
            }
        }

        if (!distancias.containsKey(destinoId)) {
            return ResultadoDijkstra.vazio();
        }

        List<Long> caminho = reconstruirCaminho(predecessores, origemId, destinoId);
        return new ResultadoDijkstra(
                caminho,
                distancias.get(destinoId),
                tempos.get(destinoId)
        );
    }

    private List<Long> reconstruirCaminho(Map<Long, Long> predecessores,
                                          Long origemId, Long destinoId) {
        LinkedList<Long> caminho = new LinkedList<>();
        Long atual = destinoId;
        while (atual != null) {
            caminho.addFirst(atual);
            if (atual.equals(origemId)) {
                break;
            }
            atual = predecessores.get(atual);
        }
        return caminho;
    }

    private record NoFila(Long id, double distancia) {}
}
