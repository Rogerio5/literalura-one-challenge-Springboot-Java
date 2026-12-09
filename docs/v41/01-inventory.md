# V4.1 — Inventário e baseline

Baseline imutável: 4365c9be547c2925c42f76aa8ddcb6c039e9e536; CI 48426141088 aprovado. V3.2 tag c68d04dfea482918d89fd0ce9f647d3271c211c9. PR #7 permanece draft.

| Componente | Spring Boot | Quarkus |
|---|---|---|
| JVM | Java 17 | Java 21 |
| REST | LivroController / AutorController | LivroResource / AutorResource |
| Auth | AuthController / HS256 | AuthResource / RS256 |
| RBAC | ROLE_USER / ROLE_ADMIN | ROLE_USER / ROLE_ADMIN |
| Persistência | JPA | Panache / Flyway |
| Kafka | LivroCriadoEvent | LivroCriadoEvent |

Ambos os eventos possuem id, titulo, anoPublicacao. IDs pertencem ao banco de origem; não são globais. Nenhuma alteração na baseline é permitida nesta etapa.
