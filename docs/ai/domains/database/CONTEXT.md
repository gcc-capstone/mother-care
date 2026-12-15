# MotherCare database and persistence

Use this file for shared persistence, JPA entities, constraints, transactions, schema changes, and backfills. Use `REPO-MAP.md` for paths, commands, and environment details. Follow the root `AGENTS.md` approval rules and the Schema Change workflow.

## What was verified

The form entities from [PR #71](https://github.com/gcc-capstone/mother-care/pull/71) were inspected at PR #75 head `d674611`.

- `backend/MotherCare/build.gradle` declares Spring Data JPA and a PostgreSQL runtime driver.
- The `User` entity and `UserRepository` link a Keycloak issuer and subject to a local user UUID.
- Checked-in runtime configuration sets `spring.jpa.hibernate.ddl-auto=update` and enables SQL initialization. Hibernate can alter the connected schema. Verify the effective settings and database target before starting the backend.
- PR #71 adds JPA entities and repositories for `forms` and `form_responses`. The entities use Hibernate JSON mapping for `form_content`; each response has non-null foreign keys to a form and parent and a submission date. PR #71 did not add a migration or changelog.
- `application-test.properties` configures in-memory H2. The checked-in context-loading test activates the `test` profile. Verify effective settings before running it in a different environment.
- `docker-compose.yml` defines separate PostgreSQL services for MotherCare and Keycloak. Keep the database targets distinct when reviewing a migration, backup, restore, or command.

## Schema sources and proposals

Start with the checked-in entities, repositories, configuration, and any migration files. Establish the actual schema-management process before changing it. The November ER diagram and PostgreSQL model are proposals, not proof of the deployed schema.

The merged PR #71 models persist definitions and responses but do not implement the November proposal’s assignment or version guarantees. PR #75 adds no database write path: the portals use independent fixtures. When wiring submission, use the [response history decision](../../DECISIONS.md#store-the-submitted-question-and-answer-snapshot) and verify JSON persistence and record ownership against isolated PostgreSQL.

## Resource and goal persistence

[PR #76](https://github.com/gcc-capstone/mother-care/pull/76) at `5b69b50` uses existing Resource and Goal entities through standard JPA repository reads and transactional writes. It changes no entities, migrations, or seed scripts. The [author's verification](../../results/milestone-endpoints-carl.md) reports a local schema mismatch on the resource ID and category columns; deployed schema compatibility was not established. Verify resource identity and collection mappings and the goal enum/date mappings against isolated PostgreSQL before integration. The new goal service does not call the pre-existing native insert.

## Review a database change

1. Identify the records, ownership relationships, callers, and existing data affected by the change.
2. Explain what happens when a write fails halfway or is retried. Distinguish database constraints from application behavior.
3. Check behavior using synthetic data and a verified isolated target. PostgreSQL-specific SQL needs PostgreSQL validation; the H2 context test covers something different.
4. Ask before editing canonical schema sources or migrations. Ask separately before applying changes. Include the exact command, target database, validation plan, and recovery plan.
