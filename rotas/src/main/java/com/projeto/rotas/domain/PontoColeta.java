package com.projeto.rotas.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "ponto_coleta")
public class PontoColeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TipoPonto tipo;

    @Column(name = "capacidade_litros", nullable = false)
    private Integer capacidadeLitros;

    @Column(length = 120)
    private String bairro;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public PontoColeta() {}

    public PontoColeta(String nome, Double latitude, Double longitude,
                       TipoPonto tipo, Integer capacidadeLitros, String bairro) {
        this.nome = nome;
        this.latitude = latitude;
        this.longitude = longitude;
        this.tipo = tipo;
        this.capacidadeLitros = capacidadeLitros;
        this.bairro = bairro;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public TipoPonto getTipo() { return tipo; }
    public void setTipo(TipoPonto tipo) { this.tipo = tipo; }
    public Integer getCapacidadeLitros() { return capacidadeLitros; }
    public void setCapacidadeLitros(Integer capacidadeLitros) { this.capacidadeLitros = capacidadeLitros; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PontoColeta that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
