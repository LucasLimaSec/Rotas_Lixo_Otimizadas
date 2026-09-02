package com.projeto.rotas.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "rota")
public class Rota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "caminhao_id", nullable = false)
    private Caminhao caminhao;

    @Column(name = "distancia_total_metros", nullable = false)
    private Double distanciaTotalMetros;

    @Column(name = "tempo_total_segundos", nullable = false)
    private Integer tempoTotalSegundos;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToMany
    @JoinTable(
        name = "rota_ponto",
        joinColumns = @JoinColumn(name = "rota_id"),
        inverseJoinColumns = @JoinColumn(name = "ponto_coleta_id")
    )
    @OrderColumn(name = "ordem")
    private List<PontoColeta> pontos = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Rota() {}

    public Rota(Caminhao caminhao, Double distanciaTotalMetros, Integer tempoTotalSegundos) {
        this.caminhao = caminhao;
        this.distanciaTotalMetros = distanciaTotalMetros;
        this.tempoTotalSegundos = tempoTotalSegundos;
    }

    public Long getId() { return id; }
    public Caminhao getCaminhao() { return caminhao; }
    public void setCaminhao(Caminhao caminhao) { this.caminhao = caminhao; }
    public Double getDistanciaTotalMetros() { return distanciaTotalMetros; }
    public void setDistanciaTotalMetros(Double distanciaTotalMetros) { this.distanciaTotalMetros = distanciaTotalMetros; }
    public Integer getTempoTotalSegundos() { return tempoTotalSegundos; }
    public void setTempoTotalSegundos(Integer tempoTotalSegundos) { this.tempoTotalSegundos = tempoTotalSegundos; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<PontoColeta> getPontos() { return pontos; }
    public void setPontos(List<PontoColeta> pontos) { this.pontos = pontos; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Rota rota)) return false;
        return Objects.equals(id, rota.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
