# MotherCare resources and referrals

Use this file for the resource catalog, recommendations, referrals, private
feedback, and follow-ups. Read Identity and Access when changing who can view
or act on a recommendation, referral, or feedback record.

## Current implementation

At [PR #76](https://github.com/gcc-capstone/mother-care/pull/76) head `5b69b50`, both portals still render a mock catalog. Start at `src/screens/Resources.tsx` and `src/api/resources.ts` in each app. Admin Web also has a mock `createResource`.

The Spring slice adds list, detail, create, and full-replacement update at `/mother-care/api/v1/resources`, using the existing resource model and repository. Signed-in Mother and Admin roles can read the catalog; writes are Admin-only. Neither portal calls this API yet. Verify the intended visibility of response fields and PostgreSQL compatibility before wiring it into the portals. See the [PR #76 results](../../results/milestone-endpoints-carl.md).

## Assignment flow in PR #77

At [PR #77](https://github.com/gcc-capstone/mother-care/pull/77) head `e91e982`, Admin Web `src/screens/Resources.tsx` uses `src/api/resourceAssignments.ts` for a live parent/resource picker and assignment POST. Mother PWA uses the corresponding API module to display assigned resource names in its Resources screen. General catalog cards in both apps still come from `src/api/resources.ts` mocks.

All API paths have prefix `/mother-care/api/v1`.

| Route | Access and response |
| --- | --- |
| `GET /resource-assignment-options` | Admin receives valid parent and resource IDs/names. |
| `POST /mothers/{motherId}/resource-assignments` | Admin supplies a resource ID. Saves or reuses the link and records the actor/time on first assignment. |
| `GET /me/resource-assignments` | Mother with a Parent profile reads her own links. Response fields are assignment ID, resource ID, current resource name, and assignment time. |

Both assignment responses use explicit DTOs and no-store caching. Parent identity for `/me` comes from the authenticated issuer/subject lookup. The link's unique pair and transactional parent lock protect repeated resource assignment. Resource name edits remain visible on existing assigned cards after reload.

PR #76's catalog endpoints can coexist with this picker using the same Resource IDs. Wiring the general catalog screens still requires agreement on returned fields, including staff notes. Assignment-specific feedback and follow-up workflows remain outside this slice. See [PR #77 results](../../results/pr-77.md).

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
