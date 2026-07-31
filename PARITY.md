# Matriz de paridade .NET → Java

Esta matriz registra o que foi portado do projeto `clean-architecture .net` para
`clean-architecture-java`. A equivalência é funcional e arquitetural; cada plataforma
usa a implementação idiomática de seu ecossistema.

## Toolchain

| Referência .NET | Versão Java |
|---|---|
| .NET 10 LTS | Java 25 LTS |
| ASP.NET Core 10 | Spring Boot 4.1.0 |
| MSBuild/NuGet | Maven Wrapper 3.9.16 |
| C# | Java |

## Camadas

| Projeto .NET | Módulo Java | Responsabilidade |
|---|---|---|
| `src/SharedKernel` | `src/SharedKernel` | `Result`, erros, entidade e eventos |
| `src/Domain` | `src/Domain` | modelo e regras de domínio |
| `src/Application` | `src/Application` | comandos, queries, handlers e portas |
| `src/Infrastructure` | `src/Infrastructure` | persistência, auth, cache e adapters |
| `src/Web.Api` | `src/Web.Api` | HTTP, segurança, rate limit e telemetria |
| `tests/Application.UnitTests` | `tests/Application.UnitTests` | testes de handlers e validação |
| `tests/ArchitectureTests` | `tests/ArchitectureTests` | regras de dependência |
| `tests/IntegrationTests` | `tests/IntegrationTests` | API e PostgreSQL reais |

Dentro de cada módulo Java, `src/main/java` e `src/main/resources` são source sets
padronizados pelo Maven. Esse nível adicional não existe no `.csproj`, mas não cria
uma nova camada arquitetural.

## Recursos funcionais

| Capacidade do .NET | Implementação Java | Estado |
|---|---|---|
| Commands e queries | interfaces `Command`/`Query` e handlers Spring | equivalente |
| Behaviors de logging e validação | aspects sobre os handlers | equivalente |
| Todos: list/get/create/update/complete/copy/delete | slices e endpoints dedicados | equivalente |
| Users: register/login/refresh/get by id | slices e endpoints dedicados | equivalente |
| Query de usuário por e-mail | slice `users/getbyemail` | equivalente |
| `Result` e catálogo de erros | `SharedKernel` e `ApiResults` | equivalente |
| Domain events | eventos no domínio + dispatcher na persistência | equivalente |
| EF Core + mappings externos | JPA + `META-INF/orm.xml` | equivalente |
| Migrations | Flyway | equivalente |
| PostgreSQL | PostgreSQL 17 | equivalente |
| Hybrid cache | Caffeine via porta `CacheStore` | aproximado |
| JWT access token | JJWT com issuer e audience | equivalente |
| Refresh token com rotação | repositório e rotação transacional | equivalente |
| Permission `users:access` | Spring Method Security | equivalente |
| Rate limiting global/auth | Bucket4j | equivalente |
| ProblemDetails | RFC 7807 `ProblemDetail` | equivalente |
| OpenAPI | springdoc/Swagger UI | equivalente |
| Health checks | Spring Boot Actuator em `/health` | equivalente |
| Serilog estruturado | SLF4J com console ECS | equivalente |
| Seq + OpenTelemetry | OTLP traces, metrics e logs para Seq | equivalente |
| Correlation id e duração HTTP | servlet filter + MDC | equivalente |
| Docker Compose | Web API + PostgreSQL + Seq | equivalente |

## Contratos HTTP

| Método e rota .NET | Java | Corpo/resultado |
|---|---|---|
| `POST /users/register` | igual | request de usuário; `200` + UUID |
| `POST /users/login` | igual | credenciais; `200` + tokens |
| `POST /users/refresh-token` | igual | refresh token; `200` + tokens |
| `GET /users/{userId}` | igual | `200` + usuário |
| `GET /todos?userId={id}` | igual | `200` + todos |
| `GET /todos/{id}` | igual | `200` + todo |
| `POST /todos` | igual | prioridade numérica; `200` + UUID |
| `PUT /todos/{id}` | igual | descrição; `204` |
| `PUT /todos/{id}/complete` | igual | `204` |
| `POST /todos/{id}/copy` | igual | user id; `200` + UUID |
| `DELETE /todos/{id}` | igual | `204` |

Os DTOs de todo expõem `id`, `userId`, `description`, `dueDate`, `labels`,
`isCompleted`, `createdAt` e `completedAt`, como na referência. Os ordinais de
prioridade também são idênticos: Normal `0`, Low `1`, Medium `2`, High `3`, Top `4`.

## Tradução tecnológica

| .NET | Java |
|---|---|
| Minimal API endpoint por caso de uso | `@RestController` por caso de uso |
| `appsettings.json` + `appsettings.Development.json` | `application.yml` + `application-dev.yml` |
| `ASPNETCORE_ENVIRONMENT=Development` | `SPRING_PROFILES_ACTIVE=dev` |
| FluentValidation | Jakarta Validation |
| MediatR-style handlers | interfaces próprias + Spring DI |
| decorators/pipeline behaviors | Spring AOP |
| EF Core | Spring Data JPA/Hibernate |
| `IEntityTypeConfiguration` | mapping externo `orm.xml` |
| ASP.NET JWT Bearer | Spring Security + JJWT |
| authorization policy | authority + `@PreAuthorize` |
| built-in rate limiter | Bucket4j |
| xUnit + Shouldly + NSubstitute | JUnit + AssertJ + Mockito |
| NetArchTest | ArchUnit |
| Testcontainers for .NET | Testcontainers for Java |
| analyzers + coverage | `-Werror`, Checkstyle, SpotBugs e JaCoCo |

## Compatibilidade intencional

Divergências conhecidas, mantidas de propósito e conferidas contra a referência:

- **`Users.Unauthorized` é `Failure`**, exatamente como no modelo .NET: vindo de um
  handler vira `500` (com corpo genérico `Server failure`, igual ao `CustomResults`);
  requisições sem autenticação continuam retornando `401` pelo filtro de segurança.
- **Cache (`aproximado`)**: a porta `CacheStore` sobre Caffeine não faz negative
  caching (miss de `GetTodoById` não é cacheado; o `HybridCache` cacheia o `null`)
  nem deduplica factories concorrentes (stampede). Sem efeito no contrato HTTP.
- **Evento do Copy**: o `TodoItemCreatedDomainEvent` Java carrega o UUID definitivo
  do novo item; no .NET o `Raise` ocorre antes do `Add` e captura `Guid.Empty`
  (peculiaridade da referência, não reproduzida). Nenhum dos dois tem consumidor.
- **Domain events**: despachados após o commit nos dois projetos; o Java despacha por
  aggregate salvo, o EF uma vez por unidade de trabalho — sem efeito observável.
- **Permissões**: o placeholder .NET concede qualquer permissão a usuário autenticado;
  o Java concede o conjunto estático `users:access` (única permissão usada). Mesmos
  `401`/`403` na API; divergiria apenas para permissões futuras.
- **Mensagem de validação de data**: no `GreaterThanOrEqualValidator` o
  `ComparisonValue` é renderizado como `LocalDate` ISO; o .NET renderiza
  `DateTime.Today` conforme a culture — paridade exata impossível nesse valor.
- **Seq `2025.2` + `SEQ_FEATURES_ENABLED: IngestOtlpMetrics`** (referência pina
  `2024.3`): a ingestão OTLP de métricas usada pela adaptação Serilog→OTLP só existe
  nas versões 2025.x.
- **docker-compose com healthcheck/depends_on/volume `seq-data`**: o startup Java
  (Flyway/datasource na subida) exige Postgres pronto; a referência não precisa.
- **Sonar**: o `sonar-maven-plugin` está disponível em `pluginManagement`, mas não
  executa no build (exigiria servidor SonarQube/SonarCloud).
- **Cobertura de testes é um superset deliberado da referência**: classes unitárias
  extras (`Copy`/`Delete`/`GetUserByEmail`/`GetUserById`, `UserValidatorsTests`,
  `ResultTests`), `SystemIntegrationTest` (health + `Correlation-Id`) e cenários
  extras de validação/integração. Todos os cenários da referência existem; os extras
  pinam contratos reais do port.
- **CI com gatilho `pull_request`**: a referência dispara apenas em `push` para
  `main`; o Java também valida PRs. Mesmo comando de build (`./mvnw -B verify`).
- **Buckets de rate limit expiráveis**: a referência mantém as partições do
  limiter sem expiração; o Java expira buckets ociosos (2× a janela) e limita o
  total (100k) via Caffeine. Mesmo contrato HTTP (429) — apenas higiene de
  memória, pinada por `RateLimitingIntegrationTest`.
- **`hibernate.default_batch_fetch_size: 16`**: evita N+1 na coleção `labels`
  de `GET /todos`; a referência resolve o mesmo caso projetando via LINQ numa
  única query. Sem efeito no contrato.

Última conferência de paridade: 31 de julho de 2026.
