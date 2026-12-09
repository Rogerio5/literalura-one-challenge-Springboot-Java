# V4.1 — Real runtime acceptance candidate

Runs immutable Spring Boot and Quarkus code simultaneously on isolated CI runner with Java 17 and 21, two logical PostgreSQL databases and distinct Kafka topics. Tests actual ADMIN/USER login, anonymous rejection, denied USER mutation, cross-domain JWT rejection, real REST aggregation with source-qualified IDs, and actual broker payloads.

The acceptance harness is not a production gateway. CI creates synthetic data and removes containers and keys. The separate database names are not separate database servers or database-user isolation. Shared fixture usernames/passwords are laboratory-only; signing domains and tokens differ. No central identity service, public gateway, event bridge, production TLS, frontend integration or final homologation claimed. All acceptance markers remain pending until CI succeeds.
