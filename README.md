
# 📚 LiterAlura — Engenharia de Software Full Stack

![Java 17](https://img.shields.io/badge/Java-17-orange)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F)
![Quarkus](https://img.shields.io/badge/Quarkus-3.40.2-4695EB)
![React](https://img.shields.io/badge/React-149ECA)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1)
![Apache Kafka](https://img.shields.io/badge/Apache_Kafka-231F20)
![Docker](https://img.shields.io/badge/Docker-2496ED)
![JWT](https://img.shields.io/badge/Security-JWT-black)
![JaCoCo](https://img.shields.io/badge/JaCoCo-94.41%25-brightgreen)
![Tests](https://img.shields.io/badge/Quarkus_Tests-46%2F46-brightgreen)
![Trivy](https://img.shields.io/badge/Trivy-4_Images_Passed-brightgreen)
![GitHub Actions](https://img.shields.io/badge/CI-GitHub_Actions-2088FF)
![License](https://img.shields.io/badge/License-MIT-yellow)

**Plataforma Full Stack para gerenciamento de autores e livros, desenvolvida com arquitetura REST, segurança, persistência relacional, mensageria assíncrona, observabilidade, automação de testes e integração contínua.**

O projeto evoluiu de uma aplicação Java para uma plataforma de Engenharia de Software com duas implementações independentes de backend:

- **Spring Boot — Java 17 | V3.2**
- **Quarkus — Java 21 | V4.0**

A V3.2 permanece como versão consolidada na branch `main`. A V4.0 foi homologada em ambiente isolado de CI e encontra-se em preparação para encerramento oficial.

![Capa original da LiterAlura](assets/Literalura.png)

---

## 📑 Sumário

- [Visão geral](#-visão-geral)
- [Interfaces e evidências](#-interfaces-e-evidências)
- [Funcionalidades](#-funcionalidades)
- [Arquitetura](#-arquitetura)
- [Stack tecnológica](#-stack-tecnológica)
- [Segurança](#-segurança)
- [Persistência e mensageria](#-persistência-e-mensageria)
- [Observabilidade](#-observabilidade)
- [Execução local](#-execução-local)
- [Qualidade e testes](#-qualidade-e-testes)
- [Docker e segurança de containers](#-docker-e-segurança-de-containers)
- [Benchmark comparativo](#-benchmark-comparativo)
- [Auditoria final](#-auditoria-final)
- [Estrutura do repositório](#-estrutura-do-repositório)
- [Histórico de versões](#-histórico-de-versões)
- [Roadmap](#-roadmap)
- [Documentação complementar](#-documentação-complementar)
- [Autor e licença](#-autor-e-licença)

---

## 🎯 Visão geral

A LiterAlura é um projeto de Engenharia de Software que demonstra a evolução progressiva de uma aplicação de catálogo bibliográfico para uma arquitetura Full Stack com práticas modernas de desenvolvimento.

### Objetivos técnicos

- Desenvolvimento de APIs REST.
- Arquitetura em camadas.
- Integração entre frontend e backend.
- Persistência em bancos relacionais.
- Segurança com autenticação e autorização.
- Processamento assíncrono de eventos.
- Observabilidade e monitoramento.
- Automação de testes.
- Segurança de containers.
- Integração contínua.
- Avaliação comparativa de desempenho.

### Indicadores de homologação — V4.0

| Indicador | Resultado |
|---|---:|
| Testes automatizados Java | 46/46 |
| Falhas nos testes Java | 0 |
| Cobertura de linhas JaCoCo | 94,41% |
| Cobertura de branches | 73,00% |
| Requisições Postman/Newman | 15/15 |
| Imagens Docker aprovadas | 4/4 |
| Requisições medidas no benchmark | 14.400 |
| Erros no benchmark | 0 |
| Controles da auditoria final | 10/10 |

---

## 🖼️ Interfaces e evidências

### Catálogo ilustrado — V3.0

![Captura real do catálogo ilustrado](docs/evidencias/literalura-v3/07-catalogo-ilustrado-real.png)

Captura real da aplicação React executada localmente em 09/11/2026.

As capas são ilustrações próprias utilizadas para compor a identidade visual da plataforma, não imagens de edições comerciais.

### Dashboard e monitoramento Kafka

| Visão geral | Monitoramento Kafka |
|---|---|
| ![Dashboard React](docs/evidencias/literalura-v3/01-dashboard-react.png) | ![Monitoramento Kafka](docs/evidencias/literalura-v3/03-monitoramento-kafka.png) |

### Evidências complementares

- [Cadastro de livro](docs/evidencias/literalura-v3/02-cadastro-livro.png)
- [Integração do PR V2.3](docs/evidencias/literalura-v3/04-pr-v23-merge.png)
- [Referência visual do catálogo](docs/evidencias/literalura-v3/06-referencia-visual-gerada.png)
- [Documentação do catálogo ilustrado](docs/LITERALURA_V30_CATALOGO_ILUSTRADO.md)
- [Documentação e evidências da V3.0](docs/LITERALURA_V30_STAR_EVIDENCIAS.md)

> As capturas representam ambientes locais de desenvolvimento e homologação. O projeto não possui uma implantação pública da V4.0 confirmada.

---

## 🚀 Funcionalidades

### Gerenciamento de catálogo

- Cadastro de autores.
- Cadastro de livros.
- Consulta e listagem de registros.
- Atualização de informações.
- Exclusão de registros.
- Validação de dados.
- Integridade referencial.
- Tratamento estruturado de erros HTTP.

### Interface web

- Dashboard.
- Catálogo de livros.
- Gerenciamento de autores.
- Cadastro de informações.
- Monitoramento Kafka.
- Autenticação de usuários.
- Controle de acesso por perfil.
- Documentação interativa da API.

A interface ilustrada da V3.0 também possui recursos de busca e favoritos locais.

### Segurança

- Autenticação JWT.
- Controle de acesso RBAC.
- Perfis ADMIN e USER.
- Senhas protegidas por BCrypt.
- Documentação OpenAPI com acesso controlado.
- Validação de tokens.
- Proteção de endpoints administrativos.

### Engenharia de Software

- Testes unitários e de integração.
- Testes de contratos REST.
- Testes automatizados de navegador.
- Testes Postman/Newman.
- Cobertura JaCoCo.
- Auditoria de dependências.
- Análise de vulnerabilidades em imagens Docker.
- Benchmark comparativo.
- Evidências com verificação SHA256.

---

## 🧩 Arquitetura

### Arquitetura Spring Boot — V3.x

```mermaid
flowchart LR
    UI["Frontend React"] --> API["Spring Boot REST API"]
    API --> SEC["Spring Security / JWT"]
    API --> DB[("PostgreSQL")]
    API --> PROD["Kafka Producer"]
    PROD --> TOPIC["Kafka Topic"]
    TOPIC --> CONS["Kafka Consumer"]
    CONS --> MON["Monitoramento Kafka"]
    API --> ACT["Spring Boot Actuator"]
    ACT --> PROM["Prometheus"]
    PROM --> GRAF["Grafana"]
```

### Arquitetura Quarkus — V4.0

```mermaid
flowchart LR
    USER["Usuário"] --> FRONT["React / Nginx"]
    FRONT --> API["Quarkus REST API"]
    API --> JWT["JWT RS256 / RBAC"]
    API --> SERVICE["Camada de serviços"]
    SERVICE --> PANACHE["Hibernate Panache"]
    PANACHE --> DB[("PostgreSQL")]
    FLYWAY["Flyway"] --> DB
    SERVICE --> EVENT["Evento após commit"]
    EVENT --> KAFKA["Apache Kafka"]
    KAFKA --> CONSUMER["Consumer"]
    CONSUMER --> MONITOR["Monitoramento"]
    API --> HEALTH["SmallRye Health"]
    API --> DOCS["OpenAPI / Swagger"]
```

### Arquitetura evolutiva

```mermaid
flowchart TD
    PROJECT["LiterAlura"] --> SPRING["V3.2 - Spring Boot"]
    PROJECT --> QUARKUS["V4.0 - Quarkus"]
    SPRING --> JAVA17["Java 17"]
    QUARKUS --> JAVA21["Java 21"]
    SPRING --> BENCH["Benchmark comparativo"]
    QUARKUS --> BENCH
    BENCH --> AUDIT["Auditoria e evidências"]
```

As implementações Spring Boot e Quarkus são independentes na V4.0.

A integração entre os dois backends está prevista para a V4.1.

---

## 🛠️ Stack tecnológica

| Camada | Spring Boot V3.2 | Quarkus V4.0 |
|---|---|---|
| Linguagem | Java 17 | Java 21 |
| Framework | Spring Boot 3.2.5 | Quarkus 3.40.2 |
| API REST | Spring MVC | Quarkus REST |
| ORM | Spring Data JPA / Hibernate | Hibernate Panache |
| Banco | PostgreSQL | PostgreSQL 16 |
| Migrações | Hibernate | Flyway |
| Segurança | Spring Security | SmallRye JWT |
| Assinatura JWT | HS256 | RS256 |
| Mensageria | Spring Kafka | Reactive Messaging Kafka |
| Documentação | SpringDoc OpenAPI | SmallRye OpenAPI |
| Frontend | React / TypeScript / Vite | React / Vite |
| Testes | JUnit / Mockito | JUnit / REST Assured |
| Build | Maven | Maven |
| Containers | Docker Compose | Docker Compose |
| CI | GitHub Actions | GitHub Actions |

### Ferramentas complementares

- Prometheus.
- Grafana.
- Postman.
- Newman.
- Playwright.
- JaCoCo.
- Trivy.
- Git e GitHub.
- Nginx.

---

## 🔐 Segurança

### Spring Boot V3.2

- Spring Security.
- Autenticação JWT HS256.
- Versionamento da API REST.
- Controle de acesso por perfil.
- Proteção da documentação OpenAPI.

### Quarkus V4.0

- Autenticação JWT RS256.
- Chaves RSA de 3072 bits utilizadas no laboratório CI.
- Senhas protegidas por BCrypt.
- Tokens com duração limitada.
- Validação de issuer, audience e claims.
- Controle de acesso por perfil.
- Credenciais externas ao código-fonte.
- Endpoints administrativos protegidos.
- Sessão do frontend mantida em memória.

### Matriz de permissões — V4.0

| Operação | Anônimo | USER | ADMIN |
|---|:---:|:---:|:---:|
| Login | ✅ | ✅ | ✅ |
| Health check | ✅ | ✅ | ✅ |
| Consultar livros | ❌ | ✅ | ✅ |
| Consultar autores | ❌ | ✅ | ✅ |
| Criar registros | ❌ | ❌ | ✅ |
| Atualizar registros | ❌ | ❌ | ✅ |
| Excluir registros | ❌ | ❌ | ✅ |
| Monitoramento Kafka | ❌ | ❌ | ✅ |
| OpenAPI e Swagger | ❌ | ❌ | ✅ |

### Endpoints principais — V4.0

| Método | Endpoint | Acesso |
|---|---|---|
| POST | `/api/v1/auth/login` | Público |
| GET | `/api/v1/status` | Público |
| GET | `/api/v1/livros` | USER / ADMIN |
| GET | `/api/v1/livros/{id}` | USER / ADMIN |
| POST | `/api/v1/livros` | ADMIN |
| PUT | `/api/v1/livros/{id}` | ADMIN |
| DELETE | `/api/v1/livros/{id}` | ADMIN |
| GET | `/api/v1/autores` | USER / ADMIN |
| GET | `/api/v1/autores/{id}` | USER / ADMIN |
| POST | `/api/v1/autores` | ADMIN |
| PUT | `/api/v1/autores/{id}` | ADMIN |
| DELETE | `/api/v1/autores/{id}` | ADMIN |
| GET | `/api/v1/monitoramento/kafka` | ADMIN |
| GET | `/q/openapi` | ADMIN |
| GET | `/q/swagger-ui/` | ADMIN |

---

## 🗄️ Persistência e mensageria

### PostgreSQL e Flyway

A V4.0 utiliza PostgreSQL com Hibernate ORM Panache e migrações controladas pelo Flyway.

- Criação versionada do esquema.
- Validação de integridade referencial.
- Restrições de banco de dados.
- Controle transacional.
- Validação de dados de entrada.
- Bancos independentes para cada implementação.

### Apache Kafka

O cadastro de um livro pode gerar um evento assíncrono após a confirmação da transação no banco de dados.

```mermaid
sequenceDiagram
    participant U as Usuário
    participant A as API REST
    participant P as PostgreSQL
    participant K as Apache Kafka
    participant C as Consumer

    U->>A: Cadastro de livro
    A->>P: Persistência
    P-->>A: Commit confirmado
    A->>K: LivroCriadoEvent
    K-->>C: Entrega do evento
    C->>C: Processamento
    A-->>U: Resposta HTTP
```

Exemplo de estrutura de evento:

```json
{
  "id": 1,
  "titulo": "Dom Casmurro",
  "anoPublicacao": 1899
}
```

### Monitoramento

- Eventos publicados.
- Eventos consumidos.
- Falhas de envio observadas.
- Histórico recente de até 100 eventos.

O monitoramento é mantido em memória. A publicação após commit não substitui uma implementação de Transactional Outbox nem garante entrega exatamente uma vez.

---

## 📊 Observabilidade

### Spring Boot — Prometheus e Grafana

A LiterAlura possui evidências reais de observabilidade da API Spring Boot, incluindo:

- Disponibilidade da API.
- Requisições HTTP.
- Erros HTTP 5xx.
- Tempo de resposta.
- Memória JVM.
- Conexões PostgreSQL.
- Logs estruturados.
- Request ID.

![Dashboard Grafana](docs/evidencias/literalura-v3/08-grafana-observabilidade-v30.png)

Na captura de 09/11/2026, durante uma janela de 30 minutos, foram observados:

| Indicador | Resultado observado |
|---|---:|
| Disponibilidade instantânea da API | UP |
| Requisições por minuto | Aproximadamente 4 |
| Erros HTTP 5xx por minuto | 0 |
| Heap JVM | 41,6 MiB |

Os indicadores representam a captura daquele ambiente e não constituem garantias de desempenho futuro.

### Quarkus V4.0

- SmallRye Health.
- Health checks de liveness e readiness.
- Identificação de requisições.
- Monitoramento de eventos Kafka.
- Evidências automatizadas de execução.
- Medições de CPU, memória e latência no benchmark.

---

## ▶️ Execução local

### Pré-requisitos

- Git.
- Java 17 para Spring Boot.
- Java 21 para Quarkus.
- Maven.
- Node.js compatível com Vite.
- npm.
- Docker Desktop ou Docker Engine.
- Docker Compose.

### Clonar o repositório

```bash
git clone https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java.git
cd literalura-one-challenge-Springboot-Java
```

### Spring Boot — ambiente histórico V3.0

Crie o arquivo `.env.sicredi` localmente com as configurações necessárias, incluindo `LITERALURA_DB_PASSWORD`.

Não versione credenciais no GitHub.

```powershell
docker compose --env-file .env.sicredi `
  -f compose.sicredi.yaml `
  -f compose.observabilidade.yaml `
  -f compose.kafka.yaml up -d --build
```

Em outro terminal:

```bash
cd frontend
npm ci
npm run dev
```

### Endereços do ambiente histórico

| Serviço | Endereço |
|---|---|
| Frontend React | http://127.0.0.1:5180 |
| Spring Boot API | http://127.0.0.1:8081 |
| Swagger UI | http://127.0.0.1:8081/swagger-ui/index.html |
| Actuator | http://127.0.0.1:8081/actuator/health |
| Grafana | http://127.0.0.1:3002 |
| Prometheus | http://127.0.0.1:9091 |

Para os requisitos de autenticação da V3.2, consulte a documentação e os workflows específicos dessa versão.

### Quarkus V4.0

Enquanto a V4.0 não estiver integrada à branch principal:

```bash
git switch feat/v4.0-quarkus
```

Selecione Java 21:

```bash
java -version
mvn -version
```

Configure previamente um PostgreSQL isolado, um broker Kafka e as credenciais JWT do ambiente de laboratório.

Variáveis de configuração:

| Variável | Finalidade |
|---|---|
| `V40_DB_URL` | Conexão JDBC PostgreSQL |
| `V40_DB_USER` | Usuário do banco |
| `V40_DB_PASSWORD` | Senha do banco |
| `V40_KAFKA_BOOTSTRAP` | Endereço Kafka |
| `V40_KAFKA_TOPIC` | Tópico isolado |
| `V40_JWT_PRIVATE_KEY` | Chave privada RSA |
| `V40_JWT_PUBLIC_KEY` | Chave pública RSA |
| `V40_ADMIN_USERNAME` | Usuário administrativo |
| `V40_ADMIN_PASSWORD_HASH` | Hash BCrypt ADMIN |
| `V40_USER_USERNAME` | Usuário comum |
| `V40_USER_PASSWORD_HASH` | Hash BCrypt USER |

Após configurar as dependências:

```bash
mvn -f quarkus-service/pom.xml quarkus:dev
```

### Compilação Quarkus

```bash
mvn -f quarkus-service/pom.xml clean package -DskipTests
```

### Executar aplicação empacotada

```bash
java -jar quarkus-service/target/quarkus-app/quarkus-run.jar
```

### Frontend V4.0

```bash
cd quarkus-service/frontend
npm ci
npm run dev
```

### Endereços locais V4.0

| Serviço | Endereço |
|---|---|
| Quarkus API | http://127.0.0.1:8083 |
| Frontend de desenvolvimento | http://127.0.0.1:5174 |
| Frontend preview / Compose CI | http://127.0.0.1:4174 |
| Liveness | http://127.0.0.1:8083/q/health/live |
| Readiness | http://127.0.0.1:8083/q/health/ready |
| OpenAPI | http://127.0.0.1:8083/q/openapi |
| Swagger | http://127.0.0.1:8083/q/swagger-ui/ |

A documentação OpenAPI e o Swagger da V4.0 exigem autenticação administrativa.

> Utilize bancos, credenciais e tópicos exclusivos do ambiente de desenvolvimento. Não execute os scripts de homologação contra ambientes de produção.

---

## 🧪 Qualidade e testes

### Histórico de testes

| Versão | Resultado |
|---|---:|
| V2.3 — Java | 11/11 |
| V3.1 — Java | 60/60 |
| V3.1 — Postman/Newman | 70/70 assertions |
| V3.2 — Java | 96/96 |
| V4.0 — Java | 46/46 |
| V4.0 — Postman/Newman | 15/15 |

As suítes das versões possuem escopos distintos. A quantidade de testes isoladamente não representa uma comparação direta da qualidade dos frameworks.

### Testes Quarkus V4.0

| Suíte | Testes | Resultado |
|---|---:|---|
| CatalogContractTest | 12 | PASS |
| KafkaIntegrationTest | 3 | PASS |
| OpenApiAccessTest | 7 | PASS |
| PersistenceTest | 6 | PASS |
| SecurityContractTest | 13 | PASS |
| StatusResourceTest | 5 | PASS |
| **Total** | **46** | **PASS** |

### Cobertura JaCoCo

| Métrica | Cobertos | Total | Cobertura |
|---|---:|---:|---:|
| Linhas | 135 | 143 | 94,41% |
| Branches | 73 | 100 | 73,00% |
| Instruções | 1089 | 1182 | 92,13% |
| Métodos | 90 | 97 | 92,78% |
| Classes | 34 | 36 | 94,44% |

A cobertura representa os testes JVM executados na homologação da V4.0.

### Testes de integração e aceitação

- JUnit 5.
- REST Assured.
- Postman.
- Newman.
- Playwright.
- Autenticação real ADMIN e USER.
- Validação de endpoints protegidos.
- Operações CRUD.
- Persistência PostgreSQL.
- Entrega real de eventos Kafka.
- Validação da documentação Swagger.
- Testes de navegador.
- Testes em containers.

### Integração contínua

[![V4.0 Quarkus CI](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/workflows/v40-quarkus-bootstrap.yml/badge.svg?branch=feat/v4.0-quarkus)](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/workflows/v40-quarkus-bootstrap.yml)

[Consultar todas as execuções do GitHub Actions](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions)

---

## 🐳 Docker e segurança de containers

A V4.0 possui quatro imagens Docker construídas e homologadas em ambiente CI.

| Imagem | Build | Trivy HIGH/CRITICAL |
|---|---|---|
| Backend Quarkus | PASS | 0 |
| Frontend React / Nginx | PASS | 0 |
| PostgreSQL | PASS | 0 |
| Apache Kafka | PASS | 0 |

### Hardening

- Execução do backend e frontend como usuários não root.
- Sistema de arquivos raiz somente leitura nas aplicações.
- Redução de capabilities.
- Política no-new-privileges.
- Redes isoladas.
- Limites de recursos dos containers de aplicação.
- Chaves temporárias externas às imagens.
- Verificação da identidade das imagens analisadas.
- Análise de vulnerabilidades utilizando Trivy.

### Evidências

- [Workflow Docker homologado](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48414890911)
- [Relatório Docker e Trivy da auditoria final](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48418284226/artifacts/16342130715)
- [Documentação Docker V4.0](docs/v40/10-docker-ci.md)

O resultado Trivy corresponde às vulnerabilidades HIGH e CRITICAL identificadas no momento da análise, dentro do escopo configurado.

---

## ⚡ Benchmark comparativo

### Spring Boot versus Quarkus

O benchmark compara as duas implementações da LiterAlura em um ambiente isolado de integração contínua.

### Metodologia

| Configuração | Valor |
|---|---|
| Spring Boot | 3.2.5 |
| Quarkus | 3.40.2 |
| Java Spring Boot | 17 |
| Java Quarkus | 21 |
| Heap inicial | 128 MiB |
| Heap máximo | 512 MiB |
| ActiveProcessorCount | 2 |
| Banco | PostgreSQL |
| Registros sintéticos | 20 livros |
| Repetições por framework | 3 |
| Workers | 1, 4 e 16 |
| Requisições medidas | 14.400 |
| Requisições de aquecimento | 1.200 |
| Endpoint | GET /api/v1/livros |
| Autenticação | JWT / USER |

### Resultados reais

Workflow de referência: **48418284226**.

Medianas calculadas a partir de três execuções por framework.

| Indicador | Spring Boot | Quarkus |
|---|---:|---:|
| Tempo de inicialização | 7,55 s | 3,35 s |
| Memória após inicialização | 333,34 MiB | 291,40 MiB |
| Throughput — 1 worker | 296,60 req/s | 430,15 req/s |
| Throughput — 4 workers | 774,54 req/s | 1.031,64 req/s |
| Throughput — 16 workers | 1.017,01 req/s | 1.223,34 req/s |
| Latência p50 — 16 workers | 13,29 ms | 11,15 ms |
| Latência p95 — 16 workers | 26,44 ms | 20,78 ms |
| Latência p99 — 16 workers | 37,29 ms | 39,56 ms |
| CPU — 16 workers | 2,19 s | 1,77 s |
| Pico RSS — 16 workers | 370,89 MiB | 379,63 MiB |
| Erros HTTP | 0 | 0 |

### Comparação de throughput

```mermaid
xychart-beta
    title "Throughput por concorrência"
    x-axis ["1 worker", "4 workers", "16 workers"]
    y-axis "Requisições por segundo" 0 --> 1400
    bar [296.60, 774.54, 1017.01]
    bar [430.15, 1031.64, 1223.34]
```

Primeira série: Spring Boot. Segunda série: Quarkus.

### Principais resultados observados

- Aproximadamente 55,7% de redução no tempo de inicialização.
- Aproximadamente 12,6% de redução na memória inicial.
- Aproximadamente 20,3% de aumento no throughput com 16 workers.
- Aproximadamente 21,4% de redução na latência p95 com 16 workers.
- Nenhum erro nas 14.400 requisições medidas.

O Spring Boot apresentou menor p99 e menor pico RSS no cenário de 16 workers dessa execução.

### Limitações metodológicas

Os resultados não representam uma superioridade universal de um framework sobre o outro.

A comparação envolve:

- Versões diferentes da JVM.
- Algoritmos JWT diferentes.
- Estratégias distintas de inicialização do banco.
- Configurações internas dos frameworks.
- Variação dos runners de integração contínua.
- Medição de memória do processo JVM, não do container completo.

### Evidências do benchmark

- [Primeira homologação do benchmark](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48416375845)
- [Relatório do benchmark da auditoria final](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48418284226/artifacts/16341204452)
- [Metodologia técnica](docs/v40/11-benchmark.md)

---

## 🛡️ Auditoria final

A auditoria consolidada da V4.0 foi executada no GitHub Actions, com validação das evidências, integridade dos arquivos e preservação da V3.2.

| Controle | Descrição | Resultado |
|---|---|---|
| 12A | Integridade do código | PASS |
| 12B | Preservação da V3.2 | PASS |
| 12C | Arquitetura independente | PASS |
| 12D | Segurança JWT e RBAC | PASS |
| 12E | PostgreSQL e Flyway | PASS |
| 12F | Apache Kafka | PASS |
| 12G | JUnit, JaCoCo e SHA256 | PASS |
| 12H | Docker, hardening e Trivy | PASS |
| 12I | Benchmark comparativo | PASS |
| 12J | Relatório final | PASS |

```text
V40_AUDIT_12A=PASS
V40_AUDIT_12B=PASS
V40_AUDIT_12C=PASS
V40_AUDIT_12D=PASS
V40_AUDIT_12E=PASS
V40_AUDIT_12F=PASS
V40_AUDIT_12G=PASS
V40_AUDIT_12H=PASS
V40_AUDIT_12I=PASS
V40_AUDIT_12J=PASS

V40_FINAL_AUDIT=PASS
```

### Artefatos oficiais

| Evidência | Acesso |
|---|---|
| Workflow final | [GitHub Actions](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48418284226) |
| Auditoria final | [Relatório](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48418284226/artifacts/16340887952) |
| Testes e JaCoCo | [Relatório](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48418284226/artifacts/16341757699) |
| Docker e Trivy | [Relatório](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48418284226/artifacts/16342130715) |
| Benchmark | [Relatório](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/actions/runs/48418284226/artifacts/16341204452) |

Os artefatos possuem retenção de 14 dias no GitHub Actions. Os links podem deixar de disponibilizar os arquivos após esse período.

A homologação representa a aprovação dos controles definidos para o ambiente isolado de CI, não uma autorização de implantação em produção.

---

## 📁 Estrutura do repositório

```text
literalura-one-challenge-Springboot-Java/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
│
├── frontend/
├── frontend-v32/
│
├── quarkus-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   │       └── db/migration/
│   │   └── test/
│   ├── frontend/
│   ├── docker/
│   ├── postman/
│   ├── scripts/
│   │   ├── consolidate-evidence.py
│   │   ├── docker-acceptance.sh
│   │   ├── benchmark.py
│   │   ├── benchmark.sh
│   │   └── final-audit.py
│   ├── compose.v40.yml
│   ├── pom.xml
│   └── README.md
│
├── monitoring/
├── postman/
├── assets/
│
├── docs/
│   ├── evidencias/
│   ├── releases/
│   ├── docker-hardening/
│   └── v40/
│
├── .github/
│   └── workflows/
│
├── compose.sicredi.yaml
├── compose.observabilidade.yaml
├── compose.kafka.yaml
├── pom.xml
├── LICENSE
└── README.md
```

---

## 🧭 Histórico de versões

| Versão | Principais entregas | Status |
|---|---|---|
| V2.0 | API Java, PostgreSQL e Docker | Concluída |
| V2.1 | Prometheus, Grafana e Actuator | Concluída |
| V2.2 | Logs estruturados e Request ID | Concluída |
| V2.3 | Apache Kafka Producer/Consumer | Concluída |
| V3.0 | Frontend React e catálogo ilustrado | Concluída |
| V3.1 | Contratos REST e testes de aceitação | Concluída |
| V3.2 | JWT, RBAC e versionamento REST | Consolidada |
| V4.0 | Quarkus, Java 21, benchmark e auditoria | Homologada em CI |

### Baseline V3.2

- Tag: `v3.2.0`
- Java 17.
- Spring Boot 3.2.5.
- 96 testes Java aprovados.
- Versão preservada durante o desenvolvimento da V4.0.

[Consultar tag V3.2.0](https://github.com/Rogerio5/literalura-one-challenge-Springboot-Java/tree/v3.2.0)

---

## 🗺️ Roadmap

| Versão | Objetivo | Status |
|---|---|---|
| V4.0 | Backend Quarkus independente | Homologado em CI |
| V4.1 | Integração Spring Boot e Quarkus | Planejado |
| V4.2 | Integrações JSON e XML | Planejado |
| V4.3 | Integração Oracle Database | Planejado |
| V4.4 | Consolidação da arquitetura | Planejado |

### Evoluções técnicas previstas

- Transactional Outbox.
- Monitoramento persistente de eventos.
- Maior resiliência na comunicação distribuída.
- Observabilidade distribuída.
- Ampliação dos testes de desempenho.
- Gestão do ciclo de vida de usuários.
- Rate limiting.
- Segurança de produção.
- Automação de implantação.
- Integração entre diferentes tecnologias de backend.

---

## ⚠️ Limitações e considerações

- O monitoramento Kafka é mantido em memória.
- Não há garantia de entrega exatamente uma vez.
- O catálogo não oferece leitura integral dos livros.
- Os resultados do benchmark dependem do ambiente utilizado.
- A análise Trivy não substitui testes de segurança completos.
- A cobertura JaCoCo não representa ausência de defeitos.
- Algumas imagens base utilizam tags que podem mudar.
- A V4.0 não possui implantação pública confirmada.
- A implantação em produção exige avaliações adicionais de segurança, disponibilidade e resiliência.

---

## 📚 Documentação complementar

### Spring Boot

- [Documentação Kafka V2.3](docs/LITERALURA_V23_KAFKA.md)
- [Documentação do catálogo ilustrado](docs/LITERALURA_V30_CATALOGO_ILUSTRADO.md)
- [Estudo de caso profissional — STAR V3.0](docs/LITERALURA_V30_STAR_EVIDENCIAS.md)
- [Release Notes V3.1.0](docs/releases/V3.1.0.md)
- [Evidências de aceitação V3.1.0](docs/releases/V3.1.0-acceptance.json)
- [Documentação Postman](postman/README.md)

### Quarkus V4.0

| Documento | Acesso |
|---|---|
| Inventário e arquitetura | [Documentação](docs/v40/01-inventory.md) |
| Persistência | [Documentação](docs/v40/03-persistence.md) |
| Contratos REST | [Documentação](docs/v40/04-rest-contracts.md) |
| Segurança JWT | [Documentação](docs/v40/05-security.md) |
| OpenAPI e Swagger | [Documentação](docs/v40/06-openapi.md) |
| Apache Kafka | [Documentação](docs/v40/07-kafka.md) |
| Frontend | [Documentação](docs/v40/08-frontend.md) |
| Testes consolidados | [Documentação](docs/v40/09-consolidated-tests.md) |
| Docker e CI | [Documentação](docs/v40/10-docker-ci.md) |
| Benchmark | [Documentação](docs/v40/11-benchmark.md) |
| Auditoria final | [Documentação](docs/v40/12-final-audit.md) |

---

## 👨‍💻 Autor e licença

**Rogério Augusto Sabino**

Projeto desenvolvido como parte da evolução profissional em Engenharia de Software, desenvolvimento Full Stack, arquitetura de sistemas, qualidade de software, segurança e DevOps.

- GitHub: [Rogerio5](https://github.com/Rogerio5)
- LinkedIn: [Rogério Augusto Sabino](https://www.linkedin.com/in/rogerio-augusto-sabino/)

### Licença

Este projeto é distribuído sob a licença [MIT](LICENSE).

Projeto originalmente desenvolvido como desafio LiterAlura, posteriormente expandido com novas arquiteturas, funcionalidades e práticas de Engenharia de Software.

---

**LiterAlura — Full Stack Software Engineering, Quality, Security & Performance.**
