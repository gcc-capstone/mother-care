# MotherCare context map

Use this map to choose the domain and workflow for the current task.
Paths in the tables are relative to `docs/ai/`.

- Read `REPO-MAP.md` to find the current source files, app entry points,
  fixtures, dependencies, and verified commands.
- Read [Deployment architecture](DEPLOYMENT-ARCHITECTURE.md) before working on
  hosting, public URLs, authentication across origins, or production operations.
- Read `DECISIONS.md` for confirmed project choices.
- Read `WORKING-AGREEMENTS.md` for review, evidence, and handoff conventions.
- Follow the root `AGENTS.md` for checkout choices and approval requirements.

## Find the domain

| If the task involves | Read |
| --- | --- |
| Sign-in, sessions, roles, care assignments, record ownership, or permissions | `domains/identity-access/CONTEXT.md` |
| Family profiles, children, needs, goals, mood, appointments, or meetings | `domains/family-care/CONTEXT.md` |
| Form publishing, assignments, submissions, or profile change reviews | `domains/forms/CONTEXT.md` |
| Resource catalog, recommendations, referrals, private feedback, or follow-ups | `domains/resources-referrals/CONTEXT.md` |
| Activities, event attendance, credits, rewards, or redemptions | `domains/activities-credits/CONTEXT.md` |
| Notification inbox, preferences, action links, or delivery | `domains/notifications/CONTEXT.md` |
| Persistence, schema, migrations, seeds, or backfills | `domains/database/CONTEXT.md` |

## Choose the workflow

| If the task is to | Read |
| --- | --- |
| Research a technical approach, compare Spring options, or evaluate a dependency | `workflows/technical-research/CONTEXT.md` |
| Evaluate or design an integration with an external service | `workflows/service-integration/CONTEXT.md` |
| Add or change product behavior | `workflows/feature-change/CONTEXT.md` |
| Reproduce or investigate a bug | `workflows/bug-reproduction/CONTEXT.md` |
| Simplify existing code while preserving behavior | `workflows/refactoring/CONTEXT.md` |
| Write or update code comments, module docs, flow walkthroughs, or API contracts | [Code documentation](workflows/code-documentation/CONTEXT.md) |
| Check existing documentation against code, tests, or a PR | [Documentation review](workflows/documentation-review/CONTEXT.md) |
| Plan, run, or assess checks for a code change | [Testing](workflows/testing/CONTEXT.md) |
| Review or write focused tests for an isolated unit of behavior | [Unit testing](workflows/unit-testing/CONTEXT.md) |
| Verify a journey across Mother PWA and Admin Web | `workflows/cross-app-journey/CONTEXT.md` |
| Prepare a usability session | `workflows/usability-session/CONTEXT.md` |
| Propose or validate a schema change | `workflows/schema-change/CONTEXT.md` |
| Verify who can see or change a record | `workflows/access-review/CONTEXT.md` |
| Review a change before merge | `workflows/pr-review/CONTEXT.md` |
| Walk through and debate findings from an open or merged PR | [PR review discussion](workflows/pr-review-discussion/CONTEXT.md) |
| Check whether a release is ready | `workflows/release-readiness/CONTEXT.md` |

## Route work that crosses domains

Start with the domain that owns the behavior. Read additional domain files
when the change crosses an app, record, or permission boundary.

- A missing form in Admin Web uses **Forms**, **Identity and access**, and
  **Bug reproduction**. Verify the handoff across both apps when relevant.
- Choosing how to schedule appointment reminders uses **Family and care**,
  **Notifications**, and **Technical research**. Add **Service integration**
  if the team is evaluating an external delivery provider.
- Simplifying credit calculations uses **Activities and credits** and
  **Refactoring**. Add **Database** if the change crosses the persistence
  boundary.
- Documenting how both portals sign in uses **Identity and access** and
  **Code documentation**. Use **Documentation review** to check an existing
  sign-in guide against a branch or merged PR.

## Research before choosing an approach

- Start with the current implementation, build files, and existing project
  conventions. Verify the Java and Spring Boot versions before recommending
  Spring features or dependencies.
- Compare two or three viable options when they exist. Include reuse of
  existing code or framework capabilities where it fits. Use official
  documentation for the versions MotherCare uses.
- Explain what each option adds, where it fits in MotherCare, how it will be
  tested, and what it costs to operate or maintain. Recommend the simplest
  approach that meets the stated requirements.
- When the request is for research or options, present the comparison and
  wait for a decision before implementing. Record the reason for confirmed,
  durable choices in `DECISIONS.md`.

## When context is incomplete

If a referenced file is still being set up, use the relevant code, tests,
and confirmed decisions. Flag the missing file or unresolved question.
Distinguish implemented behavior, confirmed intent, and proposals.
