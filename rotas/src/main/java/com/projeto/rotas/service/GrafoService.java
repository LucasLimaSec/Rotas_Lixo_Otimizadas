package com.projeto.rotas.service;

import com.projeto.rotas.domain.Rua;
import com.projeto.rotas.repository.RuaRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GrafoService {

    private final RuaRepository ruaRepository;

    public GrafoService(RuaRepository ruaRepository) {
        this.ruaRepository = ruaRepository;
    }

    /** Aresta do grafo: destino + peso (distância em metros) + tempo estimado. */
    public record Aresta(Long destinoId, double pesoMetros, int tempoSegundos) {}

    /**
     * Monta o grafo completo a partir de todas as ruas cadastradas.
     * Ruas de mão dupla geram aresta nos dois sentidos.
     */
    public Map<Long, List<Aresta>> montarGrafo() {
        List<Rua> ruas = ruaRepository.findAllComPontos();
        Map<Long, List<Aresta>> grafo = new HashMap<>();

        for (Rua rua : ruas) {
            Long origemId = rua.getPontoOrigem().getId();
            Long destinoId = rua.getPontoDestino().getId();
            double peso = rua.getDistanciaMetros();
            int tempo = rua.getTempoMedioSegundos();

            grafo.computeIfAbsent(origemId, k -> new ArrayList<>())
                 .add(new Aresta(destinoId, peso, tempo));

            if (Boolean.TRUE.equals(rua.getMaoDupla())) {
                grafo.computeIfAbsent(destinoId, k -> new ArrayList<>())
                     .add(new Aresta(origemId, peso, tempo));
            }
        }

        return grafo;
    }
}
