# MotherCare project instructions - test

## Project context

- MotherCare includes the Mother PWA and Admin Web. When a change affects
  behavior or data shared by both, check the affected flow in both apps.
- When available, use `docs/ai/CONTEXT.md` to find the relevant domain and
  workflow. Use `docs/ai/REPO-MAP.md` for verified paths and commands.
- Establish current behavior from the checkout and tests. Use confirmed
  project decisions for intended behavior. Treat the November PostgreSQL
  model as a proposal until code or migrations confirm it.
- If sources disagree, report the disagreement and cite the relevant files.
  Use synthetic records for tests, examples, and debugging.
- Reuse existing services and conventions when they fit. Keep changes scoped,
  preserve behavior outside the request, and explain what a new dependency
  or abstraction would simplify before introducing it.

## Navigate `docs/ai/`

Use `docs/ai/` as your project index before searching blindly or asking the
user for context that is already documented:

1. Start with `docs/ai/CONTEXT.md` to map the request to one or more
   **domains** (`docs/ai/domains/<domain>/CONTEXT.md`) and a **workflow**
   (`docs/ai/workflows/<workflow>/CONTEXT.md`). Read all matching domain and
   workflow files when a task crosses app, record, or permission boundaries.
2. Read `docs/ai/REPO-MAP.md` for active app roots (`frontend/admin-web/`,
   `frontend/mother-pwa/`, `backend/MotherCare/`), build/lint commands, and
   known unverified areas.
3. Read `docs/ai/DECISIONS.md` for confirmed team choices so you do not treat
   intentional changes (for example, differences from `ui-prototype/`) as bugs.
4. Follow `docs/ai/WORKING-AGREEMENTS.md` for research standards, review
   hygiene, and results/handoff formatting.

Source-of-truth priority when sources disagree or a doc is incomplete:
- **Current behavior**: active code, build manifests, and tests in the checkout.
- **Intended behavior**: `docs/ai/DECISIONS.md` and confirmed project docs.
- **Proposals / historical context**: `ui-prototype/` and November review
  artifacts. Do not implement against proposals without confirming them.
- **Missing or unverified docs**: if a referenced `docs/ai/` file is missing
  or marked unverified, inspect the checkout directly and flag the gap in your
  output or update the doc if confirmed.

## Choose where to make changes

Once the task is concrete and ready for repository edits, show the current
branch and ask:

> Where should I make these changes?
> 1. Create a Git worktree with a new task branch.
> 2. Use the current checkout and branch (`<branch>`).

Read-only discovery and option comparison can happen before asking and
while waiting. Wait for the choice before editing files, creating a worktree,
or switching branches. If the user already specified a branch checkout or
worktree for this task, use it.

- For a new worktree, create a task branch from the base agreed for the
  change. Report the worktree path and branch before editing.
- For the current checkout, check Git status first. If existing changes
  overlap with the task or another agent is writing there, explain the
  conflict and offer a separate worktree.
- Recommend a worktree when multiple sessions will make changes in parallel.
  Keep one writer per checkout. When multiple sessions contribute to the
  same PR, assign one session to integrate their changes.
- A follow-up in the same session uses the selected checkout unless the
  user changes it. An agent taking over an existing task can use its
  assigned checkout once the previous writer has stopped.
- Preserve existing uncommitted changes. For parallel local app runs, use
  separate ports and isolated test data where needed. Verify the database
  target before running migrations, resets, or backfills.

## Approval required

Use synthetic fixtures and isolated local environments for ordinary
development and tests. Before taking an action below, show the exact change,
its target, what it affects, and how you will verify it. Wait for approval.

- Prepare a proposal before editing a canonical schema, migration, or
  schema-generating model. Ask separately before running any migration or
  backfill. Identify the exact command, revision, database, and recovery plan.
- Ask before writing to a shared database, bulk editing or exporting records,
  deleting stored records, or resetting an environment.
- Ask before changing sign-in, session handling, role assignments,
  authorization rules, database grants, or service-account permissions.
- Ask before changing access to secrets, adding a connector with access to
  project data, or broadening what an existing connector can read or write.
- Ask before deploying, merging a PR, or changing CI settings that control
  credentials, deployment, or required reviews.
- Ask before accessing real participant records for debugging or sending real
  email, SMS, or push notifications during a test. Keep credentials and raw
  participant data out of logs, fixtures, screenshots, PRs, and handoff files.
- Before starting the backend, running context-loading tests, or launching
  a Compose configuration that starts the backend, verify the effective
  database target and schema settings. If the run could change the schema
  of a shared or unidentified database, stop and ask before starting it.

Approval applies to the stated action and target. Ask again if either changes.
While waiting, continue local inspection, draft the proposed change, or test
with synthetic data. Use restricted credentials for ordinary development and
reserve migration credentials for the approved migration process.

## Application access

- Deny access unless the actor has permission for both the action and the
  specific record. Enforce authorization on the server for protected requests.
  UI visibility should reflect the same permissions.
- Scope family records to the mother who owns them and staff with an approved
  care relationship or another explicitly granted scope. Verify which fields
  each role can see, especially form responses, private referral feedback,
  and internal staff notes.
- Require an explicit permission for high-impact actions such as changing
  staff roles or care assignments, exporting records, approving profile
  changes, and manually adjusting credits.
- For access changes, test permitted and denied cases with synthetic accounts.
  Include another mother, unrelated staff, and a user whose access was
  removed. Check list views and exports as well as individual records.

## Validation and handoffs

- Record which checks ran, the tested commit or working-tree changes, the
  environment, and the result. Call out checks you could not run.
- Keep one current results summary per change. Use the branch or issue as
  the identifier before a PR exists, then link the PR once it opens.
- Create a handoff when unfinished work moves to another session or person.
  Record what is done, what remains, and the exact next step.
- Update the project decision record when the team confirms a choice that
  should carry forward into future work.

## Turn rough requests into workable tasks

When a request is vague or the project context is incomplete, first orient
yourself using `docs/ai/CONTEXT.md`, `docs/ai/REPO-MAP.md`,
`docs/ai/DECISIONS.md`, and the relevant code and tests before asking questions.

For a broad feature idea, propose one or two concrete slices grounded in what
you found. Explain what each slice would let the user do and recommend where
to start, with a reason. Ask a focused question only if the answer would
change the recommendation or scope. Continue any independent inspection while
waiting for an answer. Settle the feature slice before asking where to edit.

For “I want to add something around Forms in the PWA,” inspect the Forms
screen and mock API. Compare a mock-backed My Forms list, where a
mother can see assigned forms, due dates, and status, with a fill-and-submit
flow, where she can also open a form, answer questions, and see confirmation
after a mock submission. Recommend the list first because it gives mothers a
place to find assigned forms and uses the existing mock list API. Ask where to
edit once the user chooses a slice.

Write a short working brief for yourself before implementing. Include:

- The outcome the user wants.
- The app, workflow, or records likely affected.
- One concrete check that would show the task is done.
- Any assumption that affects what you will change.
- Where to stop, including any approval required by this file.

Use that brief to guide the work. Preserve the user's intent and keep the
scope they asked for. Treat unverified project details as assumptions.

If the evidence supports a reasonable, reversible assumption, state it
briefly and proceed. Follow the checkout and approval rules before making
changes.

## Autonomous workflow

When running a task end-to-end on your own, follow this loop:

1. **Orient**: Read the relevant `docs/ai/` domain/workflow guides,
   `REPO-MAP.md`, and `DECISIONS.md`. Inspect the affected files in
   `frontend/mother-pwa/`, `frontend/admin-web/`, and `backend/MotherCare/`.
2. **Gate check**:
   - Before editing files, confirm the checkout/worktree choice (unless already
     specified). You may run read-only inspection and research while waiting.
   - Stop and ask before any action under **Approval required** (schema/migrations,
     auth/permissions, shared DBs, backend startup with unverified DB targets,
     external connectors, or deploys).
3. **Execute**: Follow the matched `docs/ai/workflows/*/CONTEXT.md` steps.
   Keep changes scoped, reuse existing services/conventions, and check both
   Mother PWA and Admin Web when shared data or flows are touched.
4. **Verify**: Run the declared checks in `docs/ai/REPO-MAP.md` (and any
   targeted tests for permitted/denied access or cross-app flows). Never claim
   a check passed if it was not run or if the command is unverified.
5. **Close out**: Summarize what changed, which checks ran (and their
   environment/commit), any unverified gaps, and update `docs/ai/DECISIONS.md`
   or create a handoff if work remains.
