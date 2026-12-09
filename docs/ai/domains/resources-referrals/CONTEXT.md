# MotherCare resources and referrals

Use this file for the resource catalog, recommendations, referrals, private
feedback, and follow-ups. Read Identity and Access when changing who can view
or act on a recommendation, referral, or feedback record.

## Current implementation

At commit `00f1960`, both active apps have a Resources screen that renders a
mock catalog. In each app, start at `src/screens/Resources.tsx` and
`src/api/resources.ts`. The Admin Web API also has a mock `createResource`
function. Verify backend support before treating the mock API paths as contracts.

The prototype has richer recommendation, referral, feedback, and follow-up
flows. Use `ui-prototype/admin-web/` and `ui-prototype/mother-pwa/` as design
references. Use `docs/meeting-notes.md` for client feedback.

## Product direction

- Keep catalog entries, counselor recommendations, referrals, a mother's
  feedback, and staff follow-up outcomes distinct. Verify which actions
  MotherCare needs to record for each.
- The client asked for counselor recommendations to show useful resource
  details, including location and eligibility information. If a counselor
  attaches a message, the mother should be able to see who sent it.
- Confirm who may see resource feedback and internal notes. Preserve the
  mother's feedback separately from the staff follow-up outcome.

## Review a change

1. Start with one synthetic mother and resource. Trace catalog discovery
   or recommendation through the specific follow-up the feature supports.
2. Check what each role sees, which record each action changes, and how
   the staff actor is attributed.
3. For matching or eligibility, identify the source of each rule and what
   the UI does when the available information is incomplete.
4. When the flow crosses both apps, use the Cross-app Journey workflow and
   record which steps still rely on mocks.
