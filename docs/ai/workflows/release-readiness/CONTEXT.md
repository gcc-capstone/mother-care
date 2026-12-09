# Release readiness

Use this workflow to assess a MotherCare release candidate before deploying.
Follow the root `AGENTS.md` for deployment, database, and shared-environment
approvals.

## Inputs

- The release scope, candidate commit, and intended environment.
- The included PRs and their validation results.
- The current deployment process, database configuration, and known issues.

## Check the release candidate

1. **Pin what will ship.** Record the candidate commit and which components
   changed: Admin Web, Mother PWA, backend, database, or configuration.
   Check whether the included test evidence applies to that candidate.

2. **Run the affected journeys.** Choose checks based on the changes. If a
   release changes forms, verify the affected staff-to-mother journey.
   If it changes authentication, check both app sign-ins and relevant role
   permissions. Use synthetic data in the approved test environment.

3. **Review rollout dependencies.** Identify required configuration,
   migrations, backfills, and external services. Confirm the database target
   and whether startup can alter its schema. Follow the Schema Change workflow
   for database changes.

4. **Check recovery.** Identify how to verify the deployment and how to
   restore the previous working behavior if a check fails. Account for any
   database changes that would affect the previous application version.

5. **Report readiness.** List the checks that passed, failed, or did not run.
   Give each blocker or open check an owner or next action. Recommend whether
   to proceed and present the exact deployment target for approval.

## Output

Save one release record with the candidate commit, target environment,
validation evidence, rollout dependencies, recovery plan, and remaining
blockers. Record deployment approval separately from the readiness review.
