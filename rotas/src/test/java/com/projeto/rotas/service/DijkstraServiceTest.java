package com.projeto.rotas.service;

import com.projeto.rotas.service.GrafoService.Aresta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DijkstraServiceTest {

    private DijkstraService dijkstra;

    @BeforeEach
    void setUp() {
        dijkstra = new DijkstraService();
    }

    @Test
    @DisplayName("Deve retornar caminho direto quando há aresta entre origem e destino")
    void deveEncontrarCaminhoDireto() {
        Map<Long, List<Aresta>> grafo = new HashMap<>();
        grafo.put(1L, List.of(new Aresta(2L, 100.0, 30)));

        ResultadoDijkstra resultado = dijkstra.calcularMenorCaminho(grafo, 1L, 2L);

        assertThat(resultado.encontrouCaminho()).isTrue();
        assertThat(resultado.caminho()).containsExactly(1L, 2L);
        assertThat(resultado.distanciaTotalMetros()).isEqualTo(100.0);
        assertThat(resultado.tempoTotalSegundos()).isEqualTo(30);
    }

    @Test
    @DisplayName("Deve escolher a rota mais curta entre duas alternativas")
    void deveEscolherRotaMaisCurta() {
        // 1 -> 2 direto: 500m
        // 1 -> 3 -> 2: 100 + 150 = 250m (mais curto)
        Map<Long, List<Aresta>> grafo = new HashMap<>();
        grafo.put(1L, List.of(
                new Aresta(2L, 500.0, 120),
                new Aresta(3L, 100.0, 20)
        ));
        grafo.put(3L, List.of(new Aresta(2L, 150.0, 30)));

        ResultadoDijkstra resultado = dijkstra.calcularMenorCaminho(grafo, 1L, 2L);

        assertThat(resultado.caminho()).containsExactly(1L, 3L, 2L);
        assertThat(resultado.distanciaTotalMetros()).isEqualTo(250.0);
        assertThat(resultado.tempoTotalSegundos()).isEqualTo(50);
    }

    @Test
    @DisplayName("Deve retornar resultado vazio quando destino é inalcançável")
    void deveRetornarVazioQuandoDestinoInalcancavel() {
        // 1 conecta com 2, mas 3 está isolado
        Map<Long, List<Aresta>> grafo = new HashMap<>();
        grafo.put(1L, List.of(new Aresta(2L, 100.0, 30)));

        ResultadoDijkstra resultado = dijkstra.calcularMenorCaminho(grafo, 1L, 3L);

        assertThat(resultado.encontrouCaminho()).isFalse();
        assertThat(resultado.caminho()).isEmpty();
        assertThat(resultado.distanciaTotalMetros()).isZero();
    }

    @Test
    @DisplayName("Deve retornar caminho vazio quando origem não existe no grafo")
    void deveRetornarVazioQuandoOrigemNaoExiste() {
        Map<Long, List<Aresta>> grafo = new HashMap<>();
        grafo.put(1L, List.of(new Aresta(2L, 100.0, 30)));

        ResultadoDijkstra resultado = dijkstra.calcularMenorCaminho(grafo, 99L, 2L);

        assertThat(resultado.encontrouCaminho()).isFalse();
    }

    @Test
    @DisplayName("Deve retornar caminho de tamanho 1 quando origem é igual ao destino")
    void deveTratarOrigemIgualAoDestino() {
        Map<Long, List<Aresta>> grafo = new HashMap<>();
        grafo.put(1L, List.of(new Aresta(2L, 100.0, 30)));

        ResultadoDijkstra resultado = dijkstra.calcularMenorCaminho(grafo, 1L, 1L);

        assertThat(resultado.caminho()).containsExactly(1L);
        assertThat(resultado.distanciaTotalMetros()).isZero();
        assertThat(resultado.tempoTotalSegundos()).isZero();
    }

    @Test
    @DisplayName("Deve lançar exceção quando origem é nula")
    void deveLancarExcecaoParaOrigemNula() {
        Map<Long, List<Aresta>> grafo = new HashMap<>();

        assertThatThrownBy(() -> dijkstra.calcularMenorCaminho(grafo, null, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("não podem ser nulos");
    }

    @Test
    @DisplayName("Deve lançar exceção quando destino é nulo")
    void deveLancarExcecaoParaDestinoNulo() {
        Map<Long, List<Aresta>> grafo = new HashMap<>();

        assertThatThrownBy(() -> dijkstra.calcularMenorCaminho(grafo, 1L, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Deve funcionar em grafo maior com múltiplos caminhos possíveis")
    void deveResolverGrafoComplexo() {
        // grafo em diamante com atalho:
        //     1 --10--> 2 --10--> 5
        //     |                    ^
        //     |--5--> 3 --5--> 4 --3--|
        // menor caminho: 1 -> 3 -> 4 -> 5 = 5 + 5 + 3 = 13
        Map<Long, List<Aresta>> grafo = new HashMap<>();
        grafo.put(1L, List.of(
                new Aresta(2L, 10.0, 10),
                new Aresta(3L, 5.0, 5)
        ));
        grafo.put(2L, List.of(new Aresta(5L, 10.0, 10)));
        grafo.put(3L, List.of(new Aresta(4L, 5.0, 5)));
        grafo.put(4L, List.of(new Aresta(5L, 3.0, 3)));

        ResultadoDijkstra resultado = dijkstra.calcularMenorCaminho(grafo, 1L, 5L);

        assertThat(resultado.caminho()).containsExactly(1L, 3L, 4L, 5L);
        assertThat(resultado.distanciaTotalMetros()).isEqualTo(13.0);
        assertThat(resultado.tempoTotalSegundos()).isEqualTo(13);
    }

    @Test
    @DisplayName("Deve ignorar visita a nós já processados (evitar ciclos infinitos)")
    void deveLidarComCiclos() {
        // 1 <-> 2 <-> 3 (todas com mão dupla, simulada nas duas direções)
        Map<Long, List<Aresta>> grafo = new HashMap<>();
        grafo.put(1L, List.of(new Aresta(2L, 10.0, 5)));
        grafo.put(2L, List.of(
                new Aresta(1L, 10.0, 5),
                new Aresta(3L, 20.0, 10)
        ));
        grafo.put(3L, List.of(new Aresta(2L, 20.0, 10)));

        ResultadoDijkstra resultado = dijkstra.calcularMenorCaminho(grafo, 1L, 3L);

        assertThat(resultado.caminho()).containsExactly(1L, 2L, 3L);
        assertThat(resultado.distanciaTotalMetros()).isEqualTo(30.0);
    }
}
