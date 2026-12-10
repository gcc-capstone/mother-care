# MotherCare decisions

Record confirmed choices that should guide future work. Include the reason
and a source so someone can revisit the decision when circumstances change.
Use a PR, meeting note, issue, or direct confirmation from the project owner.

If a choice changes, add a new entry and mark which earlier decision it
supersedes. Update the relevant domain guide or workflow if the change
affects how the team does the work.

## Use `frontend/` as the source for deployed frontend behavior

- **Recorded** — 2026-12-07
- **Decision** — Start in `ui-prototype/` to see how the current frontend
  design should look and flow. Use `frontend/admin-web/` and
  `frontend/mother-pwa/` for existing behavior and implementation changes.
- **Reason** — The interactive prototype was built from the Figma design.
  The team adapts it selectively in the deployed apps, revising flows
  based on feedback and team judgment.
- **Source** — Direct confirmation during the MotherCare repo-map review
  and the ICM follow-up.
- **Implication** — When the prototype and deployed frontend differ, check
  the feedback or decision behind the difference before treating it as a bug.

## Pending confirmation — Form response source and history (PR #71)

- **Status** — Proposed in an open PR; not yet a confirmed team decision.
- **Proposed model** — Each form response has a required reference to its
  source form and parent, and stores a copy of the form content.
- **Open question** — Whether the copied content is the canonical historical
  snapshot, or whether forms and assignments need immutable published versions.
- **Source** — [PR #71](https://github.com/gcc-capstone/mother-care/pull/71),
  head `9fdf88148d360f30a889af66b005c27293fc672a`.
- **Next step** — Confirm the version/history rule before recording this as a
  durable decision or expanding the schema.

## Template for new decisions

### Decision title

- **Recorded** — YYYY-MM-DD
- **Decision** — What did we choose?
- **Reason** — What requirement or tradeoff drove the choice?
- **Source** — Where was it confirmed?
- **Implication** — What should future work do because of this choice?
- **Supersedes** — Earlier decision, if applicable.
