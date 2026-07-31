# Clean Architecture Template — Java

Versão Java do projeto de referência em .NET, mantendo as mesmas camadas, casos de uso,
rotas e regras de negócio sem acoplar o domínio ao Spring ou ao JPA.

## Stack adotada

| Componente | Versão | Decisão |
|---|---:|---|
| Java | 25 LTS | LTS atual, com suporte de longo prazo |
| Spring Boot | 4.1.0 | Linha estável atual, compatível com Java 25 |
| Maven | 3.9.16 | Fixado pelo Maven Wrapper; não precisa ser instalado |
| PostgreSQL | 17 | Mesmo banco relacional usado pelo modelo |
| Testcontainers | 2.0.5 | PostgreSQL real nos testes de integração |

Spring Boot não substitui Java nem Maven: Java é a plataforma, Maven compila/testa o
projeto e Spring Boot fornece a infraestrutura da aplicação. Maven não possui conceito
de LTS; por isso o projeto fixa uma versão estável no `mvnw`.

## O que o desenvolvedor precisa instalar

Para desenvolvimento local, a opção recomendada é:

- JDK 25;
- Docker Desktop ou outro runtime Docker.

Não instale Maven manualmente. `./mvnw` baixa automaticamente o Maven 3.9.16 na
primeira execução e todos usam a mesma versão.

Quem quiser apenas executar a aplicação pode instalar somente Docker:

```bash
docker compose up --build
```

A API ficará em http://localhost:5000, o Swagger em
http://localhost:5000/swagger-ui/index.html e o Seq em http://localhost:8081.

## Desenvolvimento local

Suba PostgreSQL e Seq:

```bash
docker compose up -d postgres seq
```

Compile e execute o JAR:

```bash
./mvnw -B -pl src/Web.Api -am package -DskipTests
java -jar src/Web.Api/target/web-api-1.0.0-exec.jar --spring.profiles.active=dev
```

A API local ficará em http://localhost:8080. O profile `dev` espelha o
`appsettings.Development.json` da referência: liga Flyway, Swagger e os defaults de
desenvolvimento (segredo JWT, banco local). Sem profile, a aplicação exige
configuração explícita e falha rápido, como o `appsettings.json` base do .NET.

## Build, testes e qualidade

Testes unitários e de arquitetura, sem Docker:

```bash
./mvnw test
```

Verificação completa, com Docker ativo:

```bash
./mvnw verify
```

`verify` executa compilação com warnings tratados como erro, Checkstyle, SpotBugs,
testes unitários, regras ArchUnit, testes HTTP com Testcontainers e relatórios JaCoCo.
O CI usa o mesmo comando e o mesmo Maven Wrapper.

## Estrutura

```text
clean-architecture-java/
├── src/
│   ├── SharedKernel/          # Result, Error, Entity e DomainEvent
│   ├── Domain/                # entidades e regras; sem frameworks
│   ├── Application/           # casos de uso, CQRS, portas e behaviors
│   ├── Infrastructure/        # JPA, Flyway, JWT, cache e adapters
│   └── Web.Api/               # endpoints, ProblemDetail, OpenAPI e observabilidade
├── tests/
│   ├── Application.UnitTests/
│   ├── ArchitectureTests/
│   └── IntegrationTests/
├── config/                    # checkstyle e spotbugs
├── .mvn/wrapper/
├── docker-compose.yml
└── pom.xml
```

As dependências apontam para dentro:

```text
Web.Api -> Infrastructure -> Application -> Domain -> SharedKernel
```

`Application` também usa diretamente `SharedKernel`. `Domain` não conhece Spring,
JPA, banco de dados ou camada Web. Maven e ArchUnit impedem dependências ilegais.

O `src` repetido é intencional. Por exemplo, `src/Domain` é o módulo equivalente ao
projeto `Domain` do .NET, enquanto `src/Domain/src/main/java` é o source set padrão
interno do Maven. Preservar esse padrão mantém compatibilidade com IDEs e plugins.

## Contrato HTTP

| Método | Rota | Autenticação | Resultado de sucesso |
|---|---|---|---|
| POST | `/users/register` | pública, limitada | `200` + user id |
| POST | `/users/login` | pública, limitada | `200` + access/refresh tokens |
| POST | `/users/refresh-token` | pública, limitada | `200` + novos tokens |
| GET | `/users/{userId}` | JWT + `users:access` | `200` + usuário |
| GET | `/todos?userId={id}` | JWT | `200` + lista |
| GET | `/todos/{id}` | JWT | `200` + todo |
| POST | `/todos` | JWT | `200` + todo id |
| PUT | `/todos/{id}` | JWT | `204` |
| PUT | `/todos/{id}/complete` | JWT | `204` |
| POST | `/todos/{id}/copy` | JWT | `200` + novo todo id |
| DELETE | `/todos/{id}` | JWT | `204` |
| GET | `/health` | pública | estado da aplicação e do banco |

A prioridade recebida em `POST /todos` segue os mesmos valores numéricos do .NET:
`0 Normal`, `1 Low`, `2 Medium`, `3 High`, `4 Top`.

Falhas de domínio são entregues como RFC 7807 `ProblemDetail`. O header
`Correlation-Id` da requisição, quando presente, correlaciona os logs estruturados
ECS; métricas e traces saem por OpenTelemetry quando `OTEL_EXPORTER_OTLP_ENDPOINT`
está definido. O Docker Compose envia telemetria OTLP para o Seq.

## Configuração

As principais variáveis são:

- `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`;
- `JWT_SECRET`, `JWT_ISSUER`, `JWT_AUDIENCE`, `JWT_EXPIRATION_IN_MINUTES`;
- `RATE_LIMIT_GLOBAL_PERMIT_LIMIT`, `RATE_LIMIT_GLOBAL_WINDOW_SECONDS`;
- `RATE_LIMIT_AUTH_PERMIT_LIMIT`, `RATE_LIMIT_AUTH_WINDOW_SECONDS`;
- `OTEL_SERVICE_NAME`, `OTEL_EXPORTER_OTLP_ENDPOINT`.

Os defaults de desenvolvimento (JWT, banco) existem apenas no profile `dev`
(`application-dev.yml`). Fora dele não há fallback: configure as variáveis acima em
qualquer ambiente compartilhado ou produtivo.

## Paridade com o .NET

A correspondência entre camadas, recursos, contratos e tecnologias está documentada
em [PARITY.md](PARITY.md). O projeto .NET é apenas a referência e não é alterado por
esta implementação.

## Skills de desenvolvimento

As convenções executáveis para adicionar entidades, features e testes ou revisar a
arquitetura ficam em [.claude/skills/](.claude/skills/).
