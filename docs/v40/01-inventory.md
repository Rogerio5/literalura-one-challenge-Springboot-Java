# V4.0 — 01B inventory and architecture

Baseline: v3.2.0, c68d04dfea482918d89fd0ce9f647d3271c211c9. Recursive Git tree: 218 entries, 163 tracked files, not truncated. All legacy files are read-only for stages 01B/02.

| Root | Files |
| --- | ---: |
| .dockerignore | 1 |
| .gitattributes | 1 |
| .github | 7 |
| .gitignore | 1 |
| .mvn | 1 |
| Dockerfile.sicredi | 1 |
| LICENSE | 1 |
| README.md | 1 |
| assets | 1 |
| compose.kafka.yaml | 1 |
| compose.observabilidade.yaml | 1 |
| compose.sicredi.yaml | 1 |
| docs | 20 |
| frontend-v32 | 9 |
| frontend | 30 |
| hs_err_pid19288.log | 1 |
| monitoring | 4 |
| mvnw | 1 |
| mvnw.cmd | 1 |
| pom.xml | 1 |
| postman | 7 |
| replay_pid19288.log | 1 |
| scripts | 2 |
| src | 68 |

## Migration map

| Existing Spring Boot component | Proposed Quarkus counterpart | Stage |
| --- | --- | --- |
| Autor/Livro models, repositories, services | Hibernate ORM Panache, independent PostgreSQL schema/database | 03 |
| Controllers, DTOs, validation, error handlers, request ID | Jakarta REST, Bean Validation, exception mappers, correlation IDs | 04 |
| JWT service, auth controller, RBAC, default deny | SmallRye JWT, compatible auth contract, fail closed | 05 |
| Versioned OpenAPI and protected console | SmallRye OpenAPI and protected Swagger | 06 |
| Kafka event producer/consumer/monitor | Messaging Kafka with compatible event contract; isolated topics | 07 |
| frontend-v32 and Postman | Contract parity and separate test environment | 08 |
| Spring tests and CI | JUnit, REST Assured, packaged runtime tests, separate workflow | 09–10 |
| Observability, compose, hardened Dockerfiles | Later isolated runtime and security scan; no reuse of mutable production data | 10–12 |

Seven existing workflows, both React frontends, root Maven/Java 17, compose and monitoring remain untouched. Existing tracked hs_err_pid19288.log and replay_pid19288.log are legacy hygiene risks; not copied or modified, review separately. Full inventory paths: inventory-paths.txt. No claims of parity or production readiness.

## Decision
Use Quarkus 3.40.2 LTS (2026-12-02, community maintenance through September 2027) rather than 4.0.1 non-LTS; project version V4.0 is independent of framework version. Java 21 Temurin LTS, Maven 3.9.x, standalone quarkus-service/pom.xml, loopback 8083, test port random. Initial endpoints only status/readiness, no database, Kafka, credentials or business API. Explicit future stages implement JWT/RBAC and contracts before exposing business endpoints. V4.1 will decide integration topology; no shared database by default.

Official references: https://quarkus.io/releases/ ; https://quarkus.io/blog/quarkus-3-40-2-released/ ; https://quarkus.io/version/3.40/guides/getting-started/ ; https://adoptium.net/support/ .
