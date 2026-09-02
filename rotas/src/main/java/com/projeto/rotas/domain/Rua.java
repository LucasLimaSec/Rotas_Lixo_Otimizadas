package com.projeto.rotas.domain;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "rua")
public class Rua {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ponto_origem_id", nullable = false)
    private PontoColeta pontoOrigem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ponto_destino_id", nullable = false)
    private PontoColeta pontoDestino;

    @Column(name = "distancia_metros", nullable = false)
    private Double distanciaMetros;

    @Column(name = "tempo_medio_segundos", nullable = false)
    private Integer tempoMedioSegundos;

    @Column(name = "mao_dupla", nullable = false)
    private Boolean maoDupla = true;

    public Rua() {}

    public Rua(PontoColeta pontoOrigem, PontoColeta pontoDestino,
               Double distanciaMetros, Integer tempoMedioSegundos, Boolean maoDupla) {
        this.pontoOrigem = pontoOrigem;
        this.pontoDestino = pontoDestino;
        this.distanciaMetros = distanciaMetros;
        this.tempoMedioSegundos = tempoMedioSegundos;
        this.maoDupla = maoDupla;
    }

    public Long getId() { return id; }
    public PontoColeta getPontoOrigem() { return pontoOrigem; }
    public void setPontoOrigem(PontoColeta pontoOrigem) { this.pontoOrigem = pontoOrigem; }
    public PontoColeta getPontoDestino() { return pontoDestino; }
    public void setPontoDestino(PontoColeta pontoDestino) { this.pontoDestino = pontoDestino; }
    public Double getDistanciaMetros() { return distanciaMetros; }
    public void setDistanciaMetros(Double distanciaMetros) { this.distanciaMetros = distanciaMetros; }
    public Integer getTempoMedioSegundos() { return tempoMedioSegundos; }
    public void setTempoMedioSegundos(Integer tempoMedioSegundos) { this.tempoMedioSegundos = tempoMedioSegundos; }
    public Boolean getMaoDupla() { return maoDupla; }
    public void setMaoDupla(Boolean maoDupla) { this.maoDupla = maoDupla; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Rua rua)) return false;
        return Objects.equals(id, rua.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
