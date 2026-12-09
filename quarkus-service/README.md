# LiterAlura Quarkus V4.0 bootstrap

Independent Maven project, Java 21, Quarkus 3.40.2 LTS. Run from repo root with Java 21 selected: `mvn -f quarkus-service/pom.xml clean verify`. Development: `mvn -f quarkus-service/pom.xml quarkus:dev`. Packaged: `java -jar quarkus-service/target/quarkus-app/quarkus-run.jar`. Loopback only, port 8083. GET /api/v1/status, /q/health/live, /q/health/ready. No real database or broker, no business API or authentication yet; do not deploy. Root Spring Boot remains Java 17. See docs/v40/01-inventory.md.
