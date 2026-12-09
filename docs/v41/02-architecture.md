# V4.1 — Arquitetura integrada (contrato inicial)

Spring é proprietário do catálogo legado; Quarkus é proprietário do catálogo independente. Uma fachada de leitura consulta ambos, identifica a origem e nunca grava em dois bancos. Não há sincronização automática de registros nesta fase.

```mermaid
flowchart LR
  Client --> Gateway
  Gateway --> Spring
  Gateway --> Quarkus
  Spring --> DB1[(PostgreSQL Spring)]
  Quarkus --> DB2[(PostgreSQL Quarkus)]
  Spring --> K1[Kafka Spring topic]
  Quarkus --> K2[Kafka Quarkus topic]
```

Gateway futuro: autenticação própria, autorização antes de roteamento, identidade de serviço de menor privilégio por upstream, sem encaminhar JWT HS256 para Quarkus ou RS256 para Spring. TLS obrigatório fora do loopback. Sem fallback silencioso; falha de upstream retorna erro explícito. Timeout limitado, sem retry de mutações. Correlation ID gerado no gateway. Kafka usa tópicos separados e envelope com origem e versão; adaptação futura dos eventos legados, sem afirmar entrega exatamente uma vez.

Este bloco entrega contrato e prova de leitura agregada com servidores HTTP simulados, não gateway público, autenticação central, broker real ou deploy.
