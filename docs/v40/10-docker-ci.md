# Stage 10 — isolated Docker acceptance
Baseline: stage 09 run 48412019283, 46 Java tests and 94.41% line coverage.
10A: V3.2 Dockerfiles and workflows inspected; copied only PostgreSQL and Kafka hardened recipes into independent module.
10B/C: packaged Java 21 and built React assets, dedicated non-root user, nginx reverse proxy.
10D/E: compose project unique per CI run, isolated data network, separate volume/topic, loopback frontend only.
10F/G: read-only backend/frontend, tmpfs, no-new-privileges, dropped capabilities, memory/PID limits. PostgreSQL entrypoint requires initialization privileges; Kafka uses upstream appuser. No production TLS or external broker authentication; lab only.
10H: strict Trivy HIGH/CRITICAL scan of all four exact image IDs. App base tags resolve at build time; pin verified digests after first successful run. PostgreSQL/Kafka recipes retain pinned sources. No vulnerability exceptions.
10I: actual containers, health, image identity, runtime non-root checks, complete Chromium CRUD/Swagger/Kafka/RBAC regression, Flyway and cleanup. Existing non-container Newman and JaCoCo regression preserved.
10J: CI only, no registry push or deploy, artifact reports, teardown. First run pending.
