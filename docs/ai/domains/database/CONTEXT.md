# MotherCare database and persistence

Use this file for shared persistence, JPA entities, constraints, transactions,
schema changes, and backfills. Use `REPO-MAP.md` for paths, commands, and
environment details. Follow the root `AGENTS.md` approval rules and the
Schema Change workflow.

## What was verified

At PR #71 head `813ce06dff41fc78af39cfe186531d6575d32c48`:

- `backend/MotherCare/build.gradle` declares Spring Data JPA and a PostgreSQL
  runtime driver.
- The backend has a `User` entity and `UserRepository`. The repository
  links a Keycloak issuer and subject to a local user UUID.
- The checked-in runtime configuration sets
  `spring.jpa.hibernate.ddl-auto=create`, with SQL initialization enabled.
  When effective, Hibernate recreates the schema at startup and can drop
  existing application data. Verify environment overrides and the effective
  database target before starting the backend.
- PR #71 adds `forms` and `form_responses` JPA entities and repositories.
  The entities use Hibernate JSON mapping for `form_content`; each response
  has non-null foreign keys to a form and parent. The PR adds sample form and
  response rows to the startup seeder. No migration or changelog is included.
- `application-test.properties` configures in-memory H2. The checked-in
  context-loading test activates the `test` profile. Verify the effective
  settings before starting the app or running tests in another environment.
- `docker-compose.yml` defines separate PostgreSQL services for MotherCare
  and Keycloak. Keep the application and identity database targets distinct
  when reviewing a command, migration, backup, or restore.

## Schema sources and proposals

Start with the checked-in entities, repositories, configuration, and any
migration files the checkout has. Establish the actual schema-management
process before changing it.

The November ER diagram and PostgreSQL model are design proposals. Their
tables and constraints need confirmation against the active schema before
they can be cited as implemented behavior.

PR #71's entities describe the current proposed JPA model, but do not confirm
the November model's assignment/version guarantees. `FormResponse` references
both its form and parent, and also stores copied JSON content. The schema does
not identify an immutable form version, so confirm which source is canonical
for historical responses before relying on version history.

## Review a database change

1. Identify the records, ownership relationships, callers, and existing
   data affected by the change.
2. Explain what happens when a write fails halfway or is retried. Identify
   which rules belong in the database and which belong in the application.
3. Check the behavior with synthetic data and a verified isolated target.
   For PostgreSQL-specific SQL, use a PostgreSQL validation path. The H2
   context-loading test covers a different check.
4. Ask before editing canonical schema sources or migrations. Ask separately
   before applying changes. Include the exact command, target database,
   validation plan, and recovery plan.
