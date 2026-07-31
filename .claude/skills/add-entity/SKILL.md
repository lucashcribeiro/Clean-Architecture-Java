---
name: add-entity
description: Add a new domain entity to the Clean Architecture template — entity class, error catalog, domain events, orm.xml mapping, repository port and adapter, and Flyway migration. Use when the user asks to add an entity, aggregate, domain model, or table.
argument-hint: <entity description, e.g. "Project with a name, owner, and list of todos">
---

# Add a Domain Entity

Create a new entity and wire it through every layer, following the `TodoItem` pattern. The domain stays framework-free: persistence mapping lives in Infrastructure's `orm.xml`.

## Files to create/modify

1. **Entity** — `src/Domain/src/main/java/.../domain/{feature}/{Entity}.java`

```java
package com.cleanarchitecture.domain.projects;

import com.cleanarchitecture.sharedkernel.Entity;

import java.time.Instant;
import java.util.UUID;

public class Project extends Entity {

    private UUID id;
    private UUID ownerId;
    private String name;
    private Instant createdAt;

    protected Project() {
        // Persistence-only constructor (mapped externally in src/Infrastructure/orm.xml).
    }

    public Project(UUID ownerId, String name, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.ownerId = ownerId;
        this.name = name;
        this.createdAt = createdAt;
    }

    // getters + setters only for mutable fields
}
```

Extends `Entity` (gives it `getDomainEvents()` + `raise(...)`), `UUID` id generated in the constructor, a `protected` no-arg constructor for JPA, **no annotations** — the domain module must not reference Spring or `jakarta.persistence` (ArchUnit enforces it).

2. **Error catalog** — `src/Domain/src/main/java/.../domain/{feature}/{Entity}Errors.java`

```java
public final class ProjectErrors {

    private ProjectErrors() {
    }

    public static Error notFound(UUID projectId) {
        return Error.notFound(
            "Projects.NotFound",
            "The project with the Id = '%s' was not found".formatted(projectId));
    }
}
```

Codes follow the `"{FeaturePlural}.{Reason}"` pattern, such as `"TodoItems.NotFound"`
and `"Users.NotFound"`. Pick the factory by semantics:
`Error.notFound` (404), `Error.conflict` (409), `Error.problem` (400), or
`Error.failure` (500). Authentication failures without a token are handled by
Spring Security and return 401.

3. **Domain events** — one record per file, `domain/.../{feature}/{Entity}{PastTenseVerb}DomainEvent.java`

```java
public record ProjectCreatedDomainEvent(UUID projectId) implements DomainEvent {
}
```

Create at minimum the `Created` event; add others as commands need them. Events carry ids, not entities.

4. **orm.xml mapping** — add an `<entity>` block to `src/Infrastructure/src/main/resources/META-INF/orm.xml`:

```xml
<entity class="com.cleanarchitecture.domain.projects.Project" access="FIELD">
  <table name="projects"/>
  <attributes>
    <id name="id">
      <column name="id"/>
    </id>
    <basic name="ownerId">
      <column name="owner_id" nullable="false"/>
    </basic>
    <basic name="name">
      <column name="name" nullable="false"/>
    </basic>
    <basic name="createdAt">
      <column name="created_at" nullable="false"/>
    </basic>
  </attributes>
</entity>
```

Relationships are id-based — entities hold foreign-key ids (`ownerId`), not object references. XSD element order inside `<attributes>` matters: `id`, `basic*`, `element-collection*`, `transient*`. Enums use `<enumerated>STRING</enumerated>`; `List<String>` uses `<element-collection>` with a `<collection-table>`.

5. **Repository port + adapter**:
   - Port in `src/Application/src/main/java/.../application/abstractions/data/{Entity}Repository.java` — only the methods use cases need (`findByIdAndOwnerId`, `save`, `delete`, ...).
   - Spring Data interface + adapter in `src/Infrastructure/src/main/java/.../infrastructure/{feature}/` following `TodoItemJpaRepository` + `TodoItemRepositoryAdapter`. The adapter's `save`/`delete` must extract the entity's domain events (`getDomainEvents()` + `clearDomainEvents()`) and hand them to `DomainEventsDispatcher.dispatch(...)` after the transaction commits — copy the `publishDomainEventsAfterCommit` pattern from `TodoItemRepositoryAdapter`.

6. **Flyway migration** — next version number in `src/Infrastructure/src/main/resources/db/migration/`:

```
V2__add_projects.sql
```

```sql
CREATE TABLE projects (
    id         uuid PRIMARY KEY,
    owner_id   uuid         NOT NULL REFERENCES users (id),
    name       varchar(255) NOT NULL,
    created_at timestamptz  NOT NULL
);

CREATE INDEX ix_projects_owner_id ON projects (owner_id);
```

Migration names are `V{n}__snake_case_description.sql`. Columns snake_case; `Instant` → `timestamptz`; `UUID` → `uuid`; enums → `varchar(255)`. Hibernate validates the schema on startup (`ddl-auto: validate`) — the migration and the orm.xml must agree.

## Rules

- The domain module references only shared-kernel — no JPA, no Spring, no application types. Persistence concerns (tables, columns, relationships) live exclusively in `orm.xml` + the migration.
- Run `./mvnw verify` when done — ArchUnit enforces the layer rules and the integration tests validate the schema against the real PostgreSQL. The build also fails on Checkstyle (phase `validate`) and SpotBugs (phase `verify`) findings — read the file/line in the console (or `target/checkstyle-result.xml` / `target/spotbugsXml.xml`) and fix the code, never the rule.
- If the user also wants use cases for the entity, continue with the `add-feature` skill.
