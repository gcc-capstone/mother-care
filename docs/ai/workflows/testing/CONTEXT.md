# Testing

Use this workflow to plan, run, or review validation for a MotherCare
change. Start with the affected behavior and the target revision.

1. **Choose checks for the change.** Use [Unit Testing](../unit-testing/CONTEXT.md)
   for isolated rules and [Cross-app Journey](../cross-app-journey/CONTEXT.md)
   for behavior shared by Mother PWA and Admin Web. Use
   [Access Review](../access-review/CONTEXT.md) for permission boundaries
   and [Schema Change](../schema-change/CONTEXT.md) for database changes.
2. **Verify the commands and environment.** Start with the
   [repository map](../../REPO-MAP.md) and check the current manifests for
   app-specific commands. Verify the effective database target and schema
   settings before starting the backend, running Spring context tests, or
   using Compose. Use synthetic fixtures and follow the root
   [project instructions](../../../../AGENTS.md) for approvals.
3. **Run or assess evidence.** Cover the success path and material failure
   cases at the appropriate layer. Confirm that reported or CI results
   apply to the revision and environment under review. Account for
   boundaries such as mocks, H2 versus PostgreSQL, and build or lint checks
   versus behavior checks.
4. **Record the outcome.** Use the [results template](../../templates/results.md)
   to capture the revision, commands or scenarios, environment, and observed
   results. Identify checks that were skipped or blocked and what they
   leave unverified.
