# Rotas_Lixo_Otimizadas (Optimized Garbage Routes)
A Java REST API that optimizes garbage truck routes using Dijkstra's algorithm.

Built with Spring Boot, Java 17, Flyway, Spring Web and JPA.
Database: PostgreSQL 16.9.

## Endpoints

| Resource | Path |
|---|---|
| Trucks | `/api/caminhoes` |
| Collection points | `/api/pontos-coleta` |
| Graph nodes | `/api/nos-grafo` |
| Graph edges (road segments) | `/api/trechos` |
| Routes (`POST /api/rotas/otimizar` computes the optimized route) | `/api/rotas` |

## Running

```bash
cd rotas
./mvnw spring-boot:run
```

The database connection is configured in `rotas/src/main/resources/application.properties` (database `rotas_lixo` on `localhost:5432`).
