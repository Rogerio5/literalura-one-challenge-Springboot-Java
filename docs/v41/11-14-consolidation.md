# V4.1 — Consolidation candidate

Prior validated run: [48430630406](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48430630406), commit 82b5636417aa2e30230558cf93bff381ec0f8214; all nine logged acceptance markers PASS.

This increment builds a non-root read-only Python gateway with Docker Compose in Linux CI; Java backends still run directly on the isolated runner and PostgreSQL/Kafka in separately provisioned containers. Host networking is a deliberate laboratory-only choice to keep all application listeners on loopback. It is not a full container stack or production network. Gateway base image tag is mutable. The fixture key mount is temporary and read-only; no credentials in evidence. No deploy.

Benchmark: 10 warmups, 100 sequential authenticated requests through the containerized gateway into both actual JVMs; p50/p95/p99 and throughput, no universal performance thresholds. Evidence JSON includes samples and SHA256. Scope audit checks V3.2 tag, V4.0 ancestor and allowed files. This is a scoped acceptance candidate, not definitive security certification or final release.

Pending: full integrated Compose for JVMs/database/broker, vulnerability scanning, browser acceptance, persistent event transport and production-grade identity, release approval. No merge or definitive tag.
