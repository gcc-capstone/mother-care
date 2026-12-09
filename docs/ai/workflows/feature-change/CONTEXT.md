# Feature change

Use this workflow to add or change MotherCare behavior. If the approach is
still open and the request is to compare options, start with Technical Research.

## Inputs

- The requested outcome, the people who will use it, and any agreed scope.
- The relevant domain context, confirmed decisions, and existing code and tests.
- The repo map for app paths, commands, and environment details.

## Implement the change

1. **Define what done means.** State the expected behavior in terms someone
   can verify. Identify who performs the action, which record it affects,
   and what the user should see on success or failure.

2. **Trace the current flow.** Start at the active app entry point and follow
   the request through the backend and persistence where applicable. Check
   both apps when one writes data the other reads. Identify mock behavior
   and confirm which contracts already exist.

3. **Choose the smallest complete change.** Reuse existing services,
   components, and conventions where they fit. Follow the repo's existing
   boundaries for request handling, business rules, and persistence.
   Keep unrelated cleanup out of the change.

4. **Check approval boundaries.** Before changing a canonical schema,
   permissions, or another protected area, prepare the proposal and follow
   the root `AGENTS.md`. Continue unaffected work while approval is pending.

5. **Implement and verify.** Exercise the feature through its normal entry
   points with synthetic data. Check the success path, the main failure
   case, and record access where relevant. Verify existing behavior that
   shares the changed code. Use the Cross-app Journey workflow when the
   selected feature depends on a handoff between Admin Web and the Mother
   PWA. Verify a PWA-only slice in the Mother PWA.

## Output

Record in the PR summary or results file:
- What behavior changed and which apps or contracts are affected.
- What was tested, at which commit, and in which environment.
- What remains unverified or requires a separate approval.

Record a durable project decision in `DECISIONS.md` after the team confirms it.
