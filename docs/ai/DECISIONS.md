# MotherCare decisions

Record confirmed choices that should guide future work. Include the reason and a source so someone can revisit the decision when circumstances change. Use a PR, meeting note, issue, or direct confirmation from the project owner.

If a choice changes, add a new entry and mark which earlier decision it supersedes. Update the relevant domain guide or workflow if it affects how the team works.

## Use `frontend/` as the source for deployed frontend behavior

- **Recorded** — 2026-12-07
- **Decision** — Start in `ui-prototype/` to see how the current frontend design should look and flow. Use `frontend/admin-web/` and `frontend/mother-pwa/` for existing behavior and implementation changes.
- **Reason** — The interactive prototype was built from the Figma design. The team adapts it selectively in the deployed apps, revising flows based on feedback and team judgment.
- **Source** — Direct confirmation during the MotherCare repo-map review and the ICM follow-up.
- **Implication** — When the prototype and deployed frontend differ, check the feedback or decision behind the difference before treating it as a bug.

## Store the submitted question and answer snapshot

- **Recorded** — 2026-12-14
- **Decision** — When wiring the submission API, save the actual questions and answers together in the response JSON. A separate immutable version table is not required for submitted-response history.
- **Reason** — Historical responses should stay readable if staff edit the source form later.
- **Source** — Joshua’s clarification during the PR #71 review. [PR #71](https://github.com/gcc-capstone/mother-care/pull/71) adds the JSON field; its example questions and answers are smoke-test fixtures, not a contract.
- **Implication** — The future service must capture the snapshot and associate it with the source form and parent. This does not settle whether a pending assignment must pin the questions originally assigned.
- **Supersedes** — The pending PR #71 decision about submitted-response history.

## Milestone 1 resource links and goal copies

- **Recorded** — 2026-12-15
- **Decision** — Resource assignments reference the live catalog row. Premade goals live in a separate `goal_templates` table. Assigning a template copies its text, category, and frequency defaults into a parent-owned `Goal`, with the selected due date and independent completion state. The source-template reference records provenance.
- **Reason** — Resource corrections should reach existing recipients. Assigned goals should preserve what each parent was asked to do when templates change.
- **Source** — Christian explicitly confirmed both models during implementation of [PR #77](https://github.com/gcc-capstone/mother-care/pull/77), reviewed at `e91e982`.
- **Implication** — The assignment picker reads templates. PR #76's `POST /goals` creates an unowned goal and does not manage templates. Template creation/editing needs a coordinated API decision. The PWA goal list is read-only for Milestone 1.
- **Compatibility** — Goal ownership, source, and staff links remain nullable for existing unowned rows. The new assignment factory requires all three. Tightening database constraints needs a separate existing-data plan.

## Milestone 1 staff assignment scope

- **Recorded** — 2026-12-15
- **Decision** — An authenticated `Admin` may assign resources and premade goals to any existing `Parent` profile. Persist the acting local user on each assignment. Mother reads require the `Mother` role and a matching local `Parent`, and query by the session-derived UUID.
- **Reason** — Counselors serve whoever is available and need to work across parents. Individual staff actions still need attribution.
- **Source** — Christian's explicit approval during [PR #77](https://github.com/gcc-capstone/mother-care/pull/77) implementation and [client meeting notes](../meeting-notes.md#meeting-with-client-notes).
- **Implication** — Parent/resource/template pickers expose IDs and names. A separate staff/parent allowlist is unnecessary for these approved assignment actions. Other sensitive fields and actions require their own permission decisions.
- **Retry behavior** — Resource assignment returns the existing parent/resource link. Each successful goal assignment creates a new goal instance. Automatic goal retry deduplication remains open.

## Template for new decisions

### Decision title

- **Recorded** — YYYY-MM-DD
- **Decision** — What did we choose?
- **Reason** — What requirement or tradeoff drove the choice?
- **Source** — Where was it confirmed?
- **Implication** — What should future work do because of this choice?
- **Supersedes** — Earlier decision, if applicable.
