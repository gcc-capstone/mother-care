# MotherCare forms and profile changes

Use this file for form creation, publishing, assignment, prefill, submission,
response history, and profile changes that may result from a response. Read
the Identity and Access context for record permissions and the Database
context for persistence or schema changes.

## Current implementation

The active frontend was reviewed at commit `00f1960`; the backend model below
was reviewed at PR #71 head `9fdf88148d360f30a889af66b005c27293fc672a`.

| Concern | Source | What exists at the reviewed commit |
| --- | --- | --- |
| Staff Forms screen | `frontend/admin-web/src/screens/Forms.tsx` | Placeholder screen. |
| Staff form API | `frontend/admin-web/src/api/forms.ts` | Mock list, lookup, save, and assignment functions. |
| Mother Forms screen | `frontend/mother-pwa/src/screens/Forms.tsx` | Placeholder screen. |
| Mother form API | `frontend/mother-pwa/src/api/forms.ts` | Mock assigned-form lookup and submission functions. |
| Frontend contracts | `src/types/index.ts` in each active app | Form, question, and assignment types. The Mother PWA also defines assigned forms and answers. |
| Prototype reference | `ui-prototype/admin-web/` and `ui-prototype/mother-pwa/` | Demonstrates form building, assignment, submission, and response review. Use it to understand prior workflows and feedback. |

PR #71 adds backend JPA entities and repositories for `Form` and
`FormResponse`. A form stores a required name, description, and JSON
`form_content`. A response stores a required name, JSON `form_content`, and
submission date, with required foreign keys to both a form and a parent. The
copied response content is not tied to an immutable form version, so version
history semantics remain unresolved. The PR adds sample forms and responses
to the startup seeder; the response seeder currently looks up forms using IDs
1 and 2. No backend form endpoints or frontend integration are included in
the PR, so the end-to-end form flow remains mock-backed.

The mock API comments describe possible endpoints. The PR #71 backend
repositories add persistence primitives, but no endpoints or API contract.
Do not treat them as connected to the mocks or as a complete assignment and
submission workflow.

## Product direction and open decisions

- Client feedback supports prefilled forms. Distinguish the suggested value
  from what the mother actually submits.
- The design notes call for one staff Forms workspace with access to previous
  forms and options to edit or copy them. They also call for collecting core
  profile information at account setup so staff can find it before a form is
  submitted.
- The November database proposal pins an assignment to a published form
  version so the original questions and answers can be read after a later
  version is published. Confirm the design before treating it as a shipped
  guarantee.
- Confirm whether copying form content into each response is sufficient for
  history, or whether responses and assignments must reference immutable form
  versions. PR #71 adds a required source-form foreign key but no version model.
- Decide which submitted answers can propose profile changes and which
  require staff review. Treat submission and profile updates as separate
  actions until the team confirms the rules.

## Review a change

1. Trace one synthetic form from staff creation or assignment to the
   Mother's PWA, submission, persistence, and staff review. Identify
   which steps use mocks and which are backed by a tested service.
2. Check that a mother can access her assigned form and that another
   account cannot. Verify the relevant staff permission and backend scope
   for assignment and review.
3. Check required and optional answers, prefill edits, and what happens if
   the mother submits twice. When versioning is in scope, assign v1, publish
   v2, and verify that the v1 assignment and its history keep v1's meaning.
4. Keep real form answers out of logs, fixtures, screenshots, and handoffs.
   The current mock submission logs answers. Review that line before wiring
   the function to real submissions.

Use the Cross-app Journey workflow for validation. Follow the Schema Change
workflow and root approval rules before editing or applying a migration.
