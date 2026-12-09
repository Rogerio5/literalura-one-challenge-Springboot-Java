# LiterAlura V3.2 — Audit 06A

Baseline V3.1: deb9b7c717b49f604de4003cee1d530f08dfbe5b. Accepted V3.2 source: dcc3ba6830778d15189f7b417f860cf7ce288977. Comparison: 8 commits ahead, 0 behind; 42 changed files within application, tests, frontend, Postman and CI.

## Verified acceptance

- [Browser and Newman](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48308921570): 96 Java tests, 20 Newman requests / 30 assertions, HTTP_RBAC, BROWSER_REACT_SWAGGER, POSTMAN_JWT_ACCEPTANCE PASS; npm audit zero vulnerabilities; Maven cache restored.
- [PostgreSQL and Kafka](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48308921472): JAVA_REGRESSION, POSTGRESQL_PERSISTENCE, KAFKA_BROKER_PAYLOAD, KAFKA_PUBLICADO_CONSUMIDO, KAFKA_JWT_RBAC, POSTGRESQL_CLEANUP, POSTGRESQL_KAFKA_CONSOLIDATED PASS.

## Security review

JWT HS256 with minimum 256-bit key, BCrypt cost 12, explicit roles, stateless sessions, issuer/audience/expiry validation, deny-all fallback. Runtime credentials supplied externally. Lab uses synthetic data and loopback. Swagger contract and monitoring restricted to ADMIN. Public static login assets and health are intentional. Browser token held in memory; logout does not revoke already issued JWT server-side. Production TLS, login throttling, key rotation, multi-user identity and durable event delivery/outbox are not certified by these tests.

## Open gates

Automated source scope and limited secret heuristics, runtime JAR and container vulnerability scans, dependency inventory and source hashes must complete. GitHub actions still use mutable version tags; pin verified upstream commits before final release. Scanner and database image tags are also mutable. No claim of complete secret history scanning, SBOM, production hardening or absence of vulnerabilities. Audit remains REVIEW_REQUIRED until results and findings are reviewed. No merge or deploy authorized.

## 06A.6 — Container remediation candidate

Audit run 48314179370 failed container scanning: PostgreSQL OS 77 HIGH / 1 CRITICAL; Kafka OS 73 HIGH / 6 CRITICAL, plus library findings. JAR scan passed. Candidate images: postgres:16.16-alpine3.25 and apache/kafka:4.3.2 (official published tags). Kafka major upgrade requires real delivery regression. No severity exceptions. Pending Trivy and functional results; image digest pinning pending. No production migration or deployment.

## 06A.9.5F — Candidate scan acceptance

Commit 99773649e6599b475515180d5745b1d53a5ff0d6: [hardening run 48319251983](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48319251983), both candidate builds and strict Trivy scans passed with zero HIGH/CRITICAL findings. Gosu source 6456aaa0f3c854d199d0f037f068eb97515b7513 built with Go 1.27.3. Existing browser and official-image regressions passed (48319251975, 48319252113). V3.2 Actions and base image references now pinned; rebuilt images remain dependent on current Alpine package repositories. The integration workflow scans each built image immediately before using its exact local image ID, then verifies container identity. A local image ID is not a registry manifest digest. Hardened runtime acceptance and final audit remain pending. No merge or deploy.
