# MotherCare database and persistence

Use this file for shared persistence, JPA entities, constraints, transactions,
schema changes, and backfills. Use `REPO-MAP.md` for paths, commands, and
environment details. Follow the root `AGENTS.md` approval rules and the
Schema Change workflow.

## What was verified

At commit `00f1960`:

- `backend/MotherCare/build.gradle` declares Spring Data JPA and a PostgreSQL
  runtime driver.
- The backend has a `User` entity and `UserRepository`. The repository
  links a Keycloak issuer and subject to a local user UUID.
- The checked-in runtime configuration sets
  `spring.jpa.hibernate.ddl-auto=update`. When effective, Hibernate can
  change the schema at startup.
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
