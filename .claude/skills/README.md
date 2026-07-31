# Clean Architecture Agent Skills for Claude Code (Java)

A skill pack that teaches Claude Code the conventions of this Java Clean Architecture template — so every feature it builds looks like you wrote it: vertical-slice use cases, custom command/query handlers, Result-based error handling, one REST controller per use case, and full test coverage.

## What's inside

| Skill | Invoke with | What it does |
|---|---|---|
| **add-feature** | `/add-feature archive a todo item` | Scaffolds a complete vertical slice: command/query, handler, validation constraints, endpoint, and unit + validation + integration tests. |
| **add-entity** | `/add-entity Project with a name and owner` | Adds a domain entity end to end: entity, error catalog, domain events, orm.xml mapping, repository port + adapter, Flyway migration. |
| **add-tests** | `/add-tests CompleteTodoCommand` | Backfills handler, validation, and integration tests for existing use cases. |
| **ca-review** | `/ca-review` | Reviews pending changes against the template's conventions: layer boundaries, error handling, security, caching, and test coverage. |

You don't have to invoke them explicitly — once installed, Claude Code picks the right skill automatically when you say things like "add an endpoint to snooze a todo."

## Installation

The skills live in `.claude/skills/`. If you cloned the template, they're already active — just open the repo in Claude Code.

To use them in another project based on this template, copy the folder:

```
your-project/
└── .claude/
    └── skills/
        ├── add-feature/
        ├── add-entity/
        ├── add-tests/
        └── ca-review/
```

## Try it

```
/add-feature snooze a todo until a given date
```

Claude will create the command, the handler (with ownership check, domain event, and cache invalidation), the endpoint, and the three test types — then build and run the tests.

## Customizing

Each skill is a plain Markdown file (`SKILL.md`, plus templates under `references/`). Renamed your packages, prefer a different test stack? Edit the templates once and every future feature follows suit. The skills are the executable version of your team's conventions doc.

---

Java port of the skill pack from [Milan Jovanović's Clean Architecture template](https://www.milanjovanovic.tech).
