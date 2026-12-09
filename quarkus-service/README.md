# LiterAlura Quarkus V4.0 bootstrap

Independent Maven project, Java 21, Quarkus 3.40.2 LTS. Run from repo root with Java 21 selected: `mvn -f quarkus-service/pom.xml clean verify`. Development: `mvn -f quarkus-service/pom.xml quarkus:dev`. Packaged: `java -jar quarkus-service/target/quarkus-app/quarkus-run.jar`. Loopback only, port 8083. GET /api/v1/status, /q/health/live, /q/health/ready. Stage 03 requires a dedicated PostgreSQL database. Set V40_DB_URL, V40_DB_USER and V40_DB_PASSWORD explicitly; never use the V3.2 database. CI uses literalura_v40_ci on port 5543 with synthetic credentials. Flyway owns schema migration and Hibernate validates it. No broker, business API or authentication yet; do not deploy. Root Spring Boot remains Java 17. See docs/v40/01-inventory.md.

Persistence acceptance test expects database literalura_v40_ci; use a disposable database of that name for local testing. CI provisions and deletes its own container.
