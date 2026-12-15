# MotherCare family and care

Use this file for family profiles, children, needs, goals, mood check-ins,
and staff care notes. Read `../identity-access/CONTEXT.md` when a change
affects who can read a record or take an action.

## Where to look

| Area | Source |
| --- | --- |
| Admin Web routes | `frontend/admin-web/src/App.tsx` |
| Staff-facing screens | `frontend/admin-web/src/screens/Mothers.tsx`, `Goals.tsx`, and `Dashboard.tsx` |
| Mother PWA routes | `frontend/mother-pwa/src/App.tsx` |
| Mother-facing screens | `frontend/mother-pwa/src/screens/Home.tsx` and `Goals.tsx` |
| Historical care flows | `ui-prototype/admin-web/src/screens/MotherDashboard.tsx` and `CareWorkflows.tsx` |
| Client feedback and intended scope | `docs/meeting-notes.md`, especially Meeting With Client Notes and UI Version 2.0 |

At commit `00f1960`, the active screens above contain placeholders or welcome
text. Verify the current backend and data contract before describing a
profile, goal, or care workflow as implemented.

## Goals backend slice

[PR #77](https://github.com/gcc-capstone/mother-care/pull/77), reviewed at `e91e982`, integrates PR #76 and adds an Admin-to-parent goal flow. Admin Web `src/screens/Goals.tsx` uses `src/api/goalAssignments.ts` to load parents/templates and assign a template with a due date. Mother PWA `src/screens/Goals.tsx` uses `src/api/goals.ts` to read assigned goals.

All API paths have prefix `/mother-care/api/v1`.

| Route | Access and behavior |
| --- | --- |
| `GET /goal-assignment-options` | Admin receives parent and template IDs/names. |
| `POST /mothers/{motherId}/goals` | Admin selects a valid Parent, template ID, and due date. Saves an independent goal copy and records the signed-in local staff user. Returns a GoalResponse. |
| `GET /me/goals` | Mother with a Parent profile reads her own goals, ordered by due date then ID. Returns ID, title, description, ISO due date, and completion state with no-store caching. |

The backend lives in `goal/GoalAssignmentController.java`, `GoalAssignmentService.java`, `GoalResponse.java`, and `GoalTemplate.java`. Templates remain separate from individual goals. PWA completion controls and template management are outside this slice. Each successful assignment POST creates a new goal, so a retry after an uncertain response can create another instance.

PR #76's Admin `/goals` CRUD endpoints still operate on the Goal entity. They create unowned rows and return raw entities. The new relationships make their response boundary an integration finding. Review it before exposing parent/staff data through those responses. See [PR #77 results](../../results/pr-77.md) and the [confirmed assignment decisions](../../DECISIONS.md#milestone-1-resource-links-and-goal-copies).

## Documented client direction

- Counselors should be able to find and read records across mothers.
  Attribute each counselor action to the person who performed it. Confirm the
  applicable staff permissions for edits, exports, and other sensitive actions.
- UI Version 2.0 calls for collecting initial profile information during
  account setup and combining the Mothers and Meeting Notes views.
- Appointments and care groups were removed from the UI Version 2.0 scope.
  The meeting notes mention Acuity integration as a possible future direction.

The prototype and proposed database model may contain screens or
relationships beyond this scope. Check the current request and confirmed
decisions before carrying them into the active app.

## Review a change

1. Identify who creates the record, who can read or edit it, and whether
   any fields are staff-only. Keep the mother's own report and staff notes
   distinct where both are captured.
2. Trace where the record is saved and where each app reads it. Record what
   you can verify from code and what still depends on proposed persistence.
3. For goals, check assignment, completion, and the effect of staff actions
   on what the mother sees. Include recurring goals only when they are in
   scope.
4. For mood check-ins or notes, verify the author, subject, visibility,
   and timestamp using synthetic records.
5. For staff edits, verify the authenticated actor is attributed correctly
   and check the relevant permission at the backend.
