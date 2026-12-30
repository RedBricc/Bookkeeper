# Repository Guidelines

## Repository housekeeping

- Before finishing, stage newly created files that belong to the task unless already staged by another agent.
- Reserve `.store/` for user-requested archives, such as production data and retired provider configuration. Keep it
  out of Git. Put temporary scripts, build and test logs, diagnostic dumps, and other agent scratch files in `.tmp/`,
  not `.store/`.

## General context

- Use the actual Bookkeeper term for each concept. Terminology accuracy is essential: do not replace established
  terms with synonyms or invented phrasing. Explain the term when needed, but keep its Bookkeeper name.
- Never use em dashes (Unicode U+2014).
- Avoid unnecessary compound modifiers.
- Take care to preserve production behavior and avoid introducing bugs or technical debt.
- If a request appears unrelated to the current thread, flag the possible thread mismatch before making changes.
  If the user confirms the topic switch, continue without repeating the warning.
- For every backend task, read and apply `.agents/skills/backend-style/SKILL.md`, including database migrations and UI.

## Compilation and verification

Run compilation and verification checks in the background while doing independent work. Before ending the turn,
wait for required checks, inspect their results, and address failures or report concrete blockers. Do not leave
verification unattended or claim success before checks finish. Subagents follow the same rule before returning.

## Ground assumptions

Verify substantive assumptions about external libraries and services against their
documentation or source code. This applies to library/framework semantics, API
signatures and return shapes, behavior that varies by version, config options, protocol/spec details, and "does X run before
or after Y" ordering questions. Your training data is frequently stale or wrong on these; the docs/source on the web are
authoritative. Reasoning from memory on library internals is the single most common reason agents confidently reach
incorrect conclusions - when in doubt, look it up.

Search for each distinct question separately. For example, check how Flyway detects a changed repeatable
migration separately from when it runs that migration.

Run the individual queries (in parallel when they are independent), read each result, then synthesize. Quote the
relevant source text in your findings so the claim is verifiable. Never read
external library internals off the local filesystem (`node_modules/`, unpacked JARs, `~/.gradle/caches/`).

When an open question can be settled by database evidence, use IntelliJ MCP to query the local or production
database as appropriate. Check production data when the question concerns actual production cases. Do not finish with
a speculative writeup and a disclaimer that you have not checked the relevant data. If verification is blocked, state
the specific blocker and the query or evidence needed to resolve the question.

## Project overview

Bookkeeper and the Vallterra wiki are separate Spring Boot applications with a shared Java 25 backend.
They use PostgreSQL, Flyway, jOOQ, Lombok and MapStruct. Check the root and module `build.gradle` files for versions.

- Run `vallterra.bookkeeper.BookkeeperApplication` on port 9696 for Vaadin management. Its configuration and views
  live under `src/main/java/vallterra/bookkeeper/`.
- Run `vallterra.wiki.WikiApplication` on port 9001 for the public site. Keep its HTTP endpoints in
  `wiki/src/main/java/vallterra/wiki/`, templates and notes in `wiki/src/main/resources/wiki/` and frontend
  sources in `wiki/frontend/`.
- Shared capabilities live in `backend/src/main/java/vallterra/bookkeeper/backend/`. Keep the applications
  independent and extend existing services and repositories before adding new ones.
- When changing configuration, check the affected `application.yml` and profile files under `src/main/resources/`
  and `wiki/src/main/resources/`, and deployment overrides in `compose.yaml`. Preserve intentional differences
  between environments. Only Bookkeeper runs application database migrations in production.

## Build and verification

Use the Gradle wrapper. Run `./gradlew clean build` for a full build and `./gradlew test` for tests.
Enable annotation processing in IntelliJ IDEA for Lombok and MapStruct.

**Check the generation database before compiling or running tests.** In `backend/build.gradle`, `compileJava` depends
on `jooqCodegen`, which depends on both `flywayClean` and `flywayMigrate`. The clean task deletes schema objects.
The default target is local `vallterra_gen`. If `gen.db.url` is set, verify that it points to a disposable
generation database. Never point these tasks at application data.

## Database development

- Add Flyway migrations under `backend/src/main/resources/db/migration/`. Use `V{version}__{description}.sql` for
  versioned changes and `R__{description}.sql` for repeatable views such as `R__adventure_view.sql`.
- Let Spring Boot apply migrations to the application database at startup. Use `./gradlew :backend:jooqCodegen`
  to refresh generated classes from the separate generation database. Never invoke standalone Flyway tasks.
- Check current generated tables, records and POJOs under `backend/build/generated-sources/jooq/org/jooq/generated/tables/`
  for exact names and types. Do not guess from migration history.
- Check which fields the database manages for the affected table. Leave trigger-managed audit fields to the trigger.

## Common Development Patterns

### Backend Development

- Use generated jOOQ tables and DAOs for data access.
- **DTOs**: Use MapStruct for mapping between entities and DTOs
- **Capability Ownership and Naming**: Follow the ownership and type-naming rules in
  [backend-style](.agents/skills/backend-style/SKILL.md).

### Bookkeeper Development (Vaadin)

- **Navigation**: Define navigation routes with the `@Route` annotation
- **Components**: Vaadin components (Grid, Form, Dialog, etc.)
- **Services**: Inject Spring services directly into Vaadin views

## Important Notes

- **A failing test is not authority to undo production behavior**: When an existing test conflicts with a recent or
  intentional production change, do not revert or rewrite either side based only on the failure. If the intended
  behavior is not already explicit in the task context, ask the user which behavior is authoritative before changing
  production code or the test.
- **Business defaults belong in services - not the database**: Do not define database defaults for business
  values. Creation services must set those values explicitly so the business behavior is visible in application code.
  The only exception is `default '{}'` for array columns, which is allowed as a storage convenience.
