# MotherCare forms and profile changes

Use this file for form creation, publishing, assignment, prefill, submission, response history, and profile changes that may result from a response. Read the Identity and Access context for record permissions and the Database context for persistence or schema changes.

## Current implementation

The frontend below is from [PR #75](https://github.com/gcc-capstone/mother-care/pull/75) at `d674611`. Both portals use independent mocks, not a shared forms API.

| Portal | Routes | Behavior |
| --- | --- | --- |
| Admin Web | `/forms`, `/forms/:formId`, `/forms/:formId/assign` | List forms, build or edit questions, and select a mother and due date. `src/api/forms.ts` saves definitions in memory and returns a synthetic assignment; it does not send that assignment to the Mother PWA. |
| Mother PWA | `/forms`, `/forms/:assignmentId` | List and open fixture assignments, require nonblank answers for required questions, and show confirmation after mock submission. `src/api/forms.ts` does not persist answers or mark an assignment complete. |

The Mother PWA mock accepts an answer map keyed by question ID. This is not a published API schema or the stored question-and-answer snapshot. The mock logs answers; do not use it with real participant data. The prototype under `ui-prototype/` remains a design reference, not deployed behavior.

The merged [PR #71](https://github.com/gcc-capstone/mother-care/pull/71) adds JPA models and repositories for `Form` and `FormResponse`. Responses require a form, a parent, a submission date, and JSON `form_content`. These entities are not wired to the PR #75 screens. See [PR #75 results](../../results/pr-75.md) for validation and follow-up.

## Cross-feature boundary at PR #77

[PR #77](https://github.com/gcc-capstone/mother-care/pull/77) head `e91e982` includes PR #75 through its merge of main. Its live resource and goal assignment paths do not wire the Forms mocks to the database. Admin Forms still uses the independent mock mother picker in `frontend/admin-web/src/api/mothers.ts`. The new assignment pickers use real Parent UUIDs and can serve as a reference when Forms integration is separately approved. Form assignment/submission behavior was inspected statically during this review and was not rerun as a browser journey. See [PR #77 results](../../results/pr-77.md).

## Admin template persistence in PR #78

[PR #78](https://github.com/gcc-capstone/mother-care/pull/78) wires Admin Web template list, detail, create, and edit to the Admin-only Spring forms API. The server generates the form ID and updates replace the stored template questions. Assignment still uses a mock mother picker and mock API; Mother PWA still uses fixture assignments and mock submission. See [PR #78 results](../../results/pr-78.md) for validation and the remaining questions.

## Product direction and open decisions

- Client feedback supports prefilled forms. Distinguish the suggested value from what the mother actually submits.
- The design notes call for one staff Forms workspace with access to previous forms and options to edit or copy them. They also call for collecting core profile information at account setup.
- The November database proposal pins assignments to published versions. This is not a shipped guarantee. Use the [response history decision](../../DECISIONS.md#store-the-submitted-question-and-answer-snapshot) for submitted answers; pending assignment versioning is separate.
- Decide which submitted answers can propose profile changes and which require staff review. Treat submission and profile updates as separate actions until confirmed.

## Assignment and submission in PR #79

[PR #79](https://github.com/gcc-capstone/mother-care/pull/79) connects Admin Web assignment and Mother PWA list, detail, and submission to Spring. Admin chooses a parent and due date; the service records staff attribution. Mother requests resolve the signed-in parent and query by that parent, not a client-supplied recipient. Submission stores the questions and answers together and completes the assignment. Pending assignments still read the live template; assigning a form does not freeze its questions. See [PR #79 results](../../results/pr-79.md).

## Review a change

1. Trace a synthetic form from staff creation or assignment to the Mother PWA, submission, persistence, and staff review. Document where mocks end.
2. Verify a mother can access her assignment and another account cannot. Verify staff permissions and server-side record access for assignment and review.
3. Check required and optional answers, prefill edits, and duplicate submission behavior. If versioning enters scope, check what happens when a form changes after assignment.
4. Keep real form answers out of logs, fixtures, screenshots, and handoffs.

Use the Cross-app Journey workflow for validation and the Schema Change workflow and root approval rules before editing or applying a migration.
