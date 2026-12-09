# MotherCare working agreements

Follow the root `AGENTS.md` for checkout choices and approval requirements.
Use `CONTEXT.md` to choose a workflow and `REPO-MAP.md` to find source files,
commands, and environment details.

## Start work

- Identify the intended outcome, affected apps or domains, and how we will
  verify the result. Inspect the current implementation before assuming a
  feature or service is missing.
- Before editing, follow the checkout choice in `AGENTS.md`. Record the branch
  and starting commit when someone else may need to resume the work.
- For parallel work, give independent changes separate worktrees and assign
  one writer per checkout. Name an integration owner when several sessions
  contribute to the same PR.

## Research and make decisions

- For research or architecture questions, inspect the current code and
  declared versions first. Check official documentation for the Spring,
  Java, or service versions relevant to the proposal.
- Compare viable options against the actual requirements. Explain what each
  adds to the codebase, its operational cost, and how the team would test
  and maintain it. Include an option that reuses existing capabilities
  when it meets the requirements.
- Recommend an approach and identify any open decision. Wait for direction
  before implementing a research recommendation.
- After the team confirms a durable choice, record the decision, reason,
  important tradeoff, and source in `DECISIONS.md`. Link the issue or PR
  for the full discussion.

## Keep changes reviewable

- Reuse existing services and conventions when they fit. Explain what a new
  dependency or abstraction would simplify before adding it.
- Keep changes scoped to the request. Preserve existing behavior outside
  that scope and record separate cleanup as follow-up work.
- When behavior crosses Mother PWA, Admin Web, and the backend, check the
  affected data or permission boundary from both sides.
- Use synthetic records and approved local environments for tests and demos.

## Prepare approvals

- Before requesting approval, show what will change, the affected files or
  environment, the risk, and how the result will be verified.
- Treat schema edits and migration execution as separate approvals. For
  execution, include the exact command, revision, database, and recovery plan.
- Before starting Spring Boot, running context-loading tests, or using
  Compose to start the backend, verify the effective database target and
  schema settings. Follow `AGENTS.md` if the run could change a shared
  or unidentified database.

## Record results and handoffs

- Keep one current results summary per change. Use the branch or issue as
  the identifier before a PR exists, then add the PR link.
- Record the tested commit or working-tree state, environment, checks run,
  results, and checks still open. Update the summary when new evidence
  changes what a reviewer needs to know.
- Save a separate run record when a comparison or release needs it, such as
  before and after a migration. Link routine test logs from the PR as needed.
- Create a handoff when unfinished work moves to another person or session.
  Capture what is done, what remains, the last verified commit, and the
  exact next step. Verify the checkout before resuming.
- Put team-facing results and handoffs in the PR or link an artifact the
  team can access. Keep credentials and raw participant data out of them.