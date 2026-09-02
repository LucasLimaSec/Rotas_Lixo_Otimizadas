package com.projeto.rotas.service;

import com.projeto.rotas.domain.Caminhao;
import com.projeto.rotas.domain.PontoColeta;
import com.projeto.rotas.domain.Rota;
import com.projeto.rotas.dto.CalcularRotaRequest;
import com.projeto.rotas.repository.CaminhaoRepository;
import com.projeto.rotas.repository.PontoColetaRepository;
import com.projeto.rotas.repository.RotaRepository;
import com.projeto.rotas.service.GrafoService.Aresta;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class RotaService {

    private final GrafoService grafoService;
    private final DijkstraService dijkstraService;
    private final CaminhaoRepository caminhaoRepository;
    private final PontoColetaRepository pontoColetaRepository;
    private final RotaRepository rotaRepository;

    public RotaService(GrafoService grafoService,
                       DijkstraService dijkstraService,
                       CaminhaoRepository caminhaoRepository,
                       PontoColetaRepository pontoColetaRepository,
                       RotaRepository rotaRepository) {
        this.grafoService = grafoService;
        this.dijkstraService = dijkstraService;
        this.caminhaoRepository = caminhaoRepository;
        this.pontoColetaRepository = pontoColetaRepository;
        this.rotaRepository = rotaRepository;
    }

    @Transactional
    public Rota calcularESalvar(CalcularRotaRequest req) {
        Caminhao caminhao = caminhaoRepository.findById(req.caminhaoId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Caminhão não encontrado: id=" + req.caminhaoId()));

        PontoColeta origem = pontoColetaRepository.findById(req.pontoOrigemId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Ponto de origem não encontrado: id=" + req.pontoOrigemId()));

        List<PontoColeta> pontosParaColetar = pontoColetaRepository.findAllById(req.pontosColetaIds());
        if (pontosParaColetar.size() != req.pontosColetaIds().size()) {
            throw new NoSuchElementException(
                    "Um ou mais pontos de coleta não foram encontrados");
        }

        Map<Long, List<Aresta>> grafo = grafoService.montarGrafo();

        double distanciaTotal = 0.0;
        int tempoTotal = 0;
        List<PontoColeta> sequenciaCompleta = new ArrayList<>();
        sequenciaCompleta.add(origem);

        Long atualId = origem.getId();
        Map<Long, PontoColeta> indicePontos = indexarPorId(pontosParaColetar);

        for (Long proximoId : req.pontosColetaIds()) {
            ResultadoDijkstra parcial = dijkstraService.calcularMenorCaminho(
                    grafo, atualId, proximoId);

            if (!parcial.encontrouCaminho()) {
                throw new IllegalStateException(
                        "Não há caminho entre os pontos %d e %d".formatted(atualId, proximoId));
            }

            distanciaTotal += parcial.distanciaTotalMetros();
            tempoTotal += parcial.tempoTotalSegundos();
            sequenciaCompleta.add(indicePontos.get(proximoId));
            atualId = proximoId;
        }

        Rota rota = new Rota(caminhao, distanciaTotal, tempoTotal);
        rota.setPontos(sequenciaCompleta);
        return rotaRepository.save(rota);
    }

    private Map<Long, PontoColeta> indexarPorId(List<PontoColeta> pontos) {
        Map<Long, PontoColeta> indice = new HashMap<>();
        for (PontoColeta p : pontos) {
            indice.put(p.getId(), p);
        }
        return indice;
    }
}
