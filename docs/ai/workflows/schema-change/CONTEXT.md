# Schema change

Use this workflow when changing a database structure, editing a migration,
or planning a backfill. Follow the root `AGENTS.md` for approvals and the
Database domain context for MotherCare's current persistence setup.

## Inputs

- The feature or problem that requires the change.
- The current entities, schema or migration evidence, and affected callers.
- The intended database and environment, if execution is requested.
- Relevant product decisions and any proposed database model. Verify the
  current schema before using a design proposal as a baseline.

## Prepare and review the change

1. **Document the current state.** Identify the affected tables, columns,
   constraints, and records. Trace the readers and writers in the backend
   and either frontend where relevant.

2. **Write the proposal.** Describe the schema change, how existing records
   are handled, and whether old and new application versions can run during
   rollout. Include a backfill only when needed. Explain how you will verify
   the change and recover if deployment or data conversion fails.

3. **Get approval to edit.** Share the proposed files and impact before
   editing canonical schema definitions, schema-generating models, or
   migration files. Wait for explicit approval. Keep the proposal outside
   those files while waiting.

4. **Verify the execution target.** Before a migration or backfill, show the
   exact command, revision, target database, expected changes, and recovery
   plan. Ask for separate approval to run it. Before starting Spring,
   running context-loading tests, or launching Compose, check whether the
   effective settings could change a shared or unidentified database.

5. **Validate on the right database engine.** Use synthetic data in an
   isolated environment. Check the intended constraints, compatibility
   with existing rows, and the affected application flows. The H2 context
   test does not exercise PostgreSQL-specific behavior.

## Output

Use the schema proposal template or the PR summary. Record:
- The proposed change, compatibility and data impact, and verification plan.
- Approval to edit and, separately, approval for each execution target.
- The actual revision applied and the verification results, when executed.
- Any checks or execution steps that remain pending.
