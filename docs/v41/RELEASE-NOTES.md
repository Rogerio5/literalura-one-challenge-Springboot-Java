# V4.1 release candidate

Prior acceptance: [48431309909](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48431309909), 12 markers passed. Full stack candidate requires new CI; no release tag or deployment.

Linux CI only; application containers use host networking but bind loopback, PostgreSQL/Kafka publish loopback. Shared lab DB role and fixture passwords are not production isolation. Bridge runs on runner, commits source offsets after acknowledged output; duplicates remain possible on crash, no DLQ or exactly-once. JWT fixture issuer is not production IdP. Mutable application base tags are scanned at build time. No automatic merge.
