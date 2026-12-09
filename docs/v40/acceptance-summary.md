# V4.0 — Evidências consolidadas

Baseline V3.2: c68d04dfea482918d89fd0ce9f647d3271c211c9 (tag v3.2.0). Commit auditado V4.0: fb787379c8306784cb234602d5dbd22b338a5d75.

[Workflow final 48418284226](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48418284226). Auditoria 12A–12J PASS. 46 testes Java, zero falhas, erros ou skips; 15 verificações Newman; Playwright; 4 imagens Trivy sem HIGH/CRITICAL no escopo analisado. JaCoCo: linhas 135/143 (94,41%), branches 73/100, instruções 1089/1182, métodos 90/97, classes 34/36.

## Benchmark (medianas de três execuções por framework)

| Métrica | Spring Boot | Quarkus |
|---|---:|---:|
| Startup (s) | 7.54587 | 3.34607 |
| RSS ready (MiB) | 333.33594 | 291.39844 |
| Req/s 1 worker | 296.599 | 430.151 |
| Req/s 4 workers | 774.536 | 1031.639 |
| Req/s 16 workers | 1017.014 | 1223.341 |
| p50 16 (ms) | 13.285 | 11.153 |
| p95 16 (ms) | 26.439 | 20.777 |
| p99 16 (ms) | 37.292 | 39.558 |
| CPU 16 (s) | 2.19 | 1.77 |
| RSS peak 16 (MiB) | 370.8945 | 379.625 |

14.400 requisições medidas, zero erros; 1.200 aquecimento. Java 17 versus 21, JWT e inicialização distintos. Heap 128–512 MiB; ActiveProcessorCount=2 não é quota. Não generalizar desempenho. Artefatos sujeitos à retenção de 14 dias. Sem deploy ou tag definitiva.
