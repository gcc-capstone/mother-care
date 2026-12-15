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

## Form template persistence in PR #78

[PR #78](https://github.com/gcc-capstone/mother-care/pull/78) adds Admin template reads and writes through the existing Form repository and JSON column, with no schema or migration changes. The new template document stores a questions list. Legacy seed objects are tested with a mocked repository and are expected to display no questions; verify seeded reads and create/edit round trips against isolated PostgreSQL. This does not write FormResponse records or change the response snapshot decision. See [PR #78 results](../../results/pr-78.md).

## Resource and goal persistence

[PR #76](https://github.com/gcc-capstone/mother-care/pull/76) at `5b69b50` uses existing Resource and Goal entities through standard JPA repository reads and transactional writes. It changes no entities, migrations, or seed scripts. The [author's verification](../../results/milestone-endpoints-carl.md) reports a local schema mismatch on the resource ID and category columns; deployed schema compatibility was not established. Verify resource identity and collection mappings and the goal enum/date mappings against isolated PostgreSQL before integration. The new goal service does not call the pre-existing native insert.

## Assignment persistence in PR #77

At [PR #77](https://github.com/gcc-capstone/mother-care/pull/77) head `e91e982`, the entity mappings add `resource_assignments`, `goal_templates`, and three nullable foreign-key columns on `goals`. Backend paths below start at `backend/MotherCare/src/main/java/org/FamilyLifeNetwork/MotherCare/`.

- `resource/ResourceAssignment.java` stores required parent, resource, assigning-user references and an assignment timestamp. A unique constraint covers `(parent_id, resource_id)`.
- `parent/ParentRepository.java` obtains a pessimistic write lock on the parent row. `ResourceAssignmentService.assign` holds it in a transaction while finding or saving the link. Sequential retries were verified locally. Simultaneous writes need a PostgreSQL concurrency check.
- `goal/GoalTemplate.java` contains reusable text, category, and frequency defaults. `Goal.fromTemplate` copies those fields into `goals` and records the source, recipient, staff user, due date, assignment time, and initial incomplete state.
- The three goal links are nullable for old rows. Queries scoped to a parent exclude unowned rows. New factory-created assignments require source, parent, and actor.
- `DatabaseSeeder.java` now seeds two templates if the template table is empty. It no longer creates the old unowned goal seeds. Existing goal rows are retained. The count-based guard does not repair a partially populated template table.
- Schema application uses the existing `ddl-auto=update` startup mechanism. No migration or backfill is included. Switching Git branches does not revert schema or database data.
- The shared `users` table stores both base users and `Parent` profiles. A foreign key to `users.id` alone does not guarantee the recipient is a Parent. Assignment services resolve recipients through `ParentRepository`.

Christian reported successful local assignment and reload tests with synthetic accounts. Read-only PostgreSQL checks during the session confirmed duplicate resource prevention, staff attribution, and goal ownership/copied text. These checks used a local sign-in workaround excluded from the PR. Fresh-environment provisioning and PR #76's raw Goal responses still need resolution. See the current [PR #77 review and results](../../results/pr-77.md).

## Form assignment and response writes in PR #79

[PR #79](https://github.com/gcc-capstone/mother-care/pull/79) adds the JPA mapping for form assignments with template, parent, assigning staff, due date, and status. Submission stores the question/answer JSON in the existing response table and updates assignment status transactionally. A response references the form and parent, not the assignment itself. The patch adds no standalone SQL migration or database guarantee of one response per assignment. See [PR #79 results](../../results/pr-79.md) for the isolated PostgreSQL checks still needed.

## Review a database change

1. Identify the records, ownership relationships, callers, and existing data affected by the change.
2. Explain what happens when a write fails halfway or is retried. Distinguish database constraints from application behavior.
3. Check behavior using synthetic data and a verified isolated target. PostgreSQL-specific SQL needs PostgreSQL validation; the H2 context test covers something different.
4. Ask before editing canonical schema sources or migrations. Ask separately before applying changes. Include the exact command, target database, validation plan, and recovery plan.
