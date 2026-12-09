# LiterAlura V3.2 — Audit 06A

Baseline V3.1: deb9b7c717b49f604de4003cee1d530f08dfbe5b. Accepted V3.2 source: dcc3ba6830778d15189f7b417f860cf7ce288977. Comparison: 8 commits ahead, 0 behind; 42 changed files within application, tests, frontend, Postman and CI.

## Verified acceptance

- [Browser and Newman](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48308921570): 96 Java tests, 20 Newman requests / 30 assertions, HTTP_RBAC, BROWSER_REACT_SWAGGER, POSTMAN_JWT_ACCEPTANCE PASS; npm audit zero vulnerabilities; Maven cache restored.
- [PostgreSQL and Kafka](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48308921472): JAVA_REGRESSION, POSTGRESQL_PERSISTENCE, KAFKA_BROKER_PAYLOAD, KAFKA_PUBLICADO_CONSUMIDO, KAFKA_JWT_RBAC, POSTGRESQL_CLEANUP, POSTGRESQL_KAFKA_CONSOLIDATED PASS.

## Security review

JWT HS256 with minimum 256-bit key, BCrypt cost 12, explicit roles, stateless sessions, issuer/audience/expiry validation, deny-all fallback. Runtime credentials supplied externally. Lab uses synthetic data and loopback. Swagger contract and monitoring restricted to ADMIN. Public static login assets and health are intentional. Browser token held in memory; logout does not revoke already issued JWT server-side. Production TLS, login throttling, key rotation, multi-user identity and durable event delivery/outbox are not certified by these tests.

## Open gates

Automated source scope and limited secret heuristics, runtime JAR and container vulnerability scans, dependency inventory and source hashes must complete. The V3.2 workflow actions and hardened-image base references are now pinned, as recorded below. No claim of complete secret history scanning, SBOM, production hardening or absence of vulnerabilities. Historical gate: REVIEW_REQUIRED before the final acceptance below. No merge or deploy authorized.

## 06A.6 — Container remediation candidate

Audit run 48314179370 failed container scanning: PostgreSQL OS 77 HIGH / 1 CRITICAL; Kafka OS 73 HIGH / 6 CRITICAL, plus library findings. JAR scan passed. Candidate images: postgres:16.16-alpine3.25 and apache/kafka:4.3.2 (official published tags). Kafka major upgrade requires real delivery regression. No severity exceptions. Pending Trivy and functional results; image digest pinning pending. No production migration or deployment.

## 06A.9.5F — Candidate scan acceptance

Commit 99773649e6599b475515180d5745b1d53a5ff0d6: [hardening run 48319251983](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48319251983), both candidate builds and strict Trivy scans passed with zero HIGH/CRITICAL findings. Gosu source 6456aaa0f3c854d199d0f037f068eb97515b7513 built with Go 1.27.3. Existing browser and official-image regressions passed (48319251975, 48319252113). V3.2 Actions and base image references now pinned; rebuilt images remain dependent on current Alpine package repositories. The integration workflow scans each built image immediately before using its exact local image ID, then verifies container identity. A local image ID is not a registry manifest digest. Hardened runtime acceptance and final audit remain pending. No merge or deploy.

## 06A.9.7 / 06A.10 — Final CI audit acceptance (2026-12-09)

**AUDIT_06A=PASS** for tested commit `c47c07acb5f70d5e18dee3dee64369923dc925a5`, scoped to the CI lab and configured HIGH/CRITICAL vulnerability gates. All four push workflows completed successfully:

- [Hardening diagnostics 48320095300](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48320095300): jobs 148359936679 (Kafka) and 148359937110 (PostgreSQL), both HIGH_COUNT=0, CRITICAL_COUNT=0, strict scan PASS.
- [Browser 48320095563](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48320095563): job 148359938710; 96 Java tests, zero failures/errors/skips; npm audit zero; HTTP_RBAC, BROWSER_REACT_SWAGGER, POSTMAN_JWT_ACCEPTANCE PASS (collection gate 20 requests/30 assertions).
- [Hardened runtime 48320095404](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48320095404): job 148359938934; JAVA_REGRESSION, HARDENED_IMAGE_SECURITY_postgres/kafka, HARDENED_RUNTIME_ID_postgres/kafka, POSTGRESQL_PERSISTENCE, KAFKA_BROKER_PAYLOAD, KAFKA_PUBLICADO_CONSUMIDO, KAFKA_JWT_RBAC, POSTGRESQL_CLEANUP, KAFKA_REAL_DELIVERY_ACCEPTANCE, POSTGRESQL_KAFKA_CONSOLIDATED all PASS.
- [Final security audit 48320095621](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48320095621): job 148359938112; source scope/secret heuristics, 96 Java tests, dependency inventory, npm audit, JAR scan, both hardened container scans, documentation gate and AUDIT_AUTOMATED_GATES PASS.

### Evidence SHA-256 (from actual job logs)

| Evidence | SHA-256 |
| --- | --- |
| Source manifest | d9b7c0462d3c2f84eeaae2a5a3333781f50def55438482dfa14fea211f37c612 |
| Maven dependency tree | e39a17040b37cacc9449c0e1cefc7755f34b7e13052874046b147fce6c431be1 |
| Runtime JAR (audit job) | 4e59e66bd0de02cb7b2614528cc6af4b2514530ceff823eef9fcda4b3e3906e6 |
| PostgreSQL tested image ID | b058de5a495a46bdf482a78410b376a0b5b3ec9e0ee3d036f10f6a99e15255bd |
| Kafka tested image ID | 5fe8e65f40df00d632e137262b26be7d8066f664c5a8159885edb67c9906acbc |
| PostgreSQL tested image archive | bd1bb23b051a4bda49fccc7b381e652bf2ecd46250305c151d5931f698b640e6 |
| Kafka tested image archive | 3a72301f552b6943b0dcbfe98063454898b0a7b71ea6ececbe316837a24897b1 |

Image IDs are local config digests, not registry manifest digests. Archives were temporary; hashes are log evidence, not downloadable artifacts. Alpine packages and vulnerability databases remain time-dependent; fresh builds require rescanning. The standalone manual Kafka workflow was not separately dispatched. No production certification, full-history secret scan, merge, deployment, or local Docker action. Next gate: 06B PR review. This documentation-only commit records results for the tested parent; subsequent CI must remain green.
