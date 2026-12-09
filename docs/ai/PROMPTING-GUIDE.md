# Prompting Codex and Claude Code in MotherCare

Open the MotherCare repo before starting a chat. The root `AGENTS.md` gives
the assistant the project rules, and the [context map](CONTEXT.md) points it
to the right domain and workflow. You can give a short prompt and let the
assistant look up the project details.

## What to put in a prompt

1. **Outcome.** Say what you want to learn, change, or verify.
2. **Evidence.** Give one concrete scenario, expected result, or issue link.
3. **Stopping point.** Say whether you want research, a review, an
   implementation, or a result saved for someone else.

> Check whether a form assigned at v1 can still be submitted after staff
> publishes v2. Use synthetic accounts, record what you verified, and stop
> before editing code.

For an editing task, specify your current checkout or a new worktree if you
already know which you want. Otherwise, the assistant should ask. The repo's
approval rules still apply to schema edits, migrations, permissions, and
deployments.

## Examples to copy

### Check that the assistant loaded the project

> Tell me which project instructions you loaded, where the active Forms code
> lives, and what you'd ask before editing files or applying a migration.
> Keep this read-only.

### Compare Spring approaches

> Research how MotherCare could send appointment reminders if the feature is
> approved. Check our Spring Boot version and what we already have for
> scheduling, persistence, and notifications. Compare viable options,
> including reuse of existing Spring features. Explain how each handles
> restarts, duplicate sends, and testing. Recommend an approach and wait for
> my decision.

### Implement a small feature

> Let staff assign one existing form to one mother and let her see it in the
> PWA. Ask which checkout to use before editing. Verify with two synthetic
> mother accounts that only the intended recipient sees the assignment. If a
> schema change is needed, show me the proposal before editing schema files.

### Reproduce a bug

> Admin Web showed a successful form assignment, but the Mother PWA didn't
> list it. Reproduce it with synthetic data. Find the first point where the
> expected result diverges and say which steps use mocks. Save the evidence
> and stop before fixing it.

### Assess a cleanup

> Review the two frontend auth clients for duplication. Identify what really
> needs to stay in sync and what differs between the apps. Propose a small
> cleanup if it would help, and explain how you'd verify sign-in, session
> expiry, and CSRF behavior. Wait before editing.

### Review a PR

> Review PR #57 read-only. Focus on the staff-to-mother handoff, record access,
> and whether the test evidence covers the current commit. Report actionable
> findings with file and line references, and list the checks you couldn't run.

### Discuss PR findings

> Use the [PR Review Discussion workflow](workflows/pr-review-discussion/CONTEXT.md)
> for PR #56. Load the relevant MotherCare project memory and design
> references. Show me the findings in priority order, then let’s discuss
> the first one. Check documentation and test evidence before giving me
> your readiness recommendation. Keep the discussion here.

> On finding 1, I think the behavior was intentional. Check the decision
> record and linked design, explain the strongest case on each side, and
> update the finding if the evidence changes.

### Verify a change

> Use the [Testing workflow](workflows/testing/CONTEXT.md) for this change.
> Follow [Unit Testing](workflows/unit-testing/CONTEXT.md) for business rules
> with their own edge cases. Tell me what ran and which behavior still needs
> a cross-app or integration check.

### Record a decision

> We chose option B because reminders must survive an app restart. Record the
> decision and reason in `docs/ai/DECISIONS.md` and link the research issue.

### Document a code path

> Use the [Code Documentation workflow](workflows/code-documentation/CONTEXT.md)
> to trace Keycloak sign-in through Mother PWA, Admin Web, and Spring Security.
> Use the [code walkthrough template](templates/code-walkthrough.md) and show
> me the draft first. Include role denial and session expiry.

### Document an API endpoint

> Use the [API contract template](templates/api-contract.md) for
> `GET /mother-care/api/v1/auth/me`. Verify the response fields and error
> statuses against the controller and security configuration. Use a synthetic
> example and tell me where the contract should live.

### Document a method in source

> Use the Code Documentation workflow to add Javadoc to the local-user upsert.
> Explain what happens on a repeat sign-in and point to the database constraint
> that the insert relies on.

### Review documentation after a PR

> Use the [Documentation Review workflow](workflows/documentation-review/CONTEXT.md)
> against PR #56. Check the backend README and identity-access guide against
> the merge commit. Keep it read-only and cite the source for each discrepancy.

### Hand off unfinished work

> Update the handoff for this branch with what's done, what's open, the last
> verified commit, and the exact next action.

## Where the result belongs

- **PR or issue** — research, review findings, and results for that change.
- **Handoff** — unfinished work someone else or a fresh chat needs to resume.
- **Domain context** — verified details that will help future work in that area.
- **`DECISIONS.md`** — confirmed project choices and why the team made them.
