package com.projeto.rotas.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "caminhao")
public class Caminhao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String placa;

    @Column(name = "capacidade_litros", nullable = false)
    private Integer capacidadeLitros;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusCaminhao status = StatusCaminhao.DISPONIVEL;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Caminhao() {}

    public Caminhao(String placa, Integer capacidadeLitros) {
        this.placa = placa;
        this.capacidadeLitros = capacidadeLitros;
    }

    public Long getId() { return id; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public Integer getCapacidadeLitros() { return capacidadeLitros; }
    public void setCapacidadeLitros(Integer capacidadeLitros) { this.capacidadeLitros = capacidadeLitros; }
    public StatusCaminhao getStatus() { return status; }
    public void setStatus(StatusCaminhao status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Caminhao that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
