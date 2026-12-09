# Cross-app journey

Use this workflow to verify a MotherCare journey that starts in one app
and should produce a result in the other.

## Inputs

- One journey with a clear starting point and expected outcome.
- The relevant domain files and confirmed product decisions.
- The branch or commit, approved test environment, and synthetic actors
  and records. Use the active apps under `frontend/`.

## Run the journey

1. **Define the handoff.** Name who acts first, which record should change,
   and what the other actor should see or be able to do. Record the
   expected result at each important step.

2. **Establish the starting state.** Identify which parts use the backend
   and which use mocks. Use separate synthetic sessions for staff and
   the mother. Verify the database target and startup settings before
   running anything covered by the root approval rules.

3. **Follow the change across both apps.** Perform the first action through
   its normal entry point. Verify the saved state where possible, then
   check the result from the other app. If persistence matters, verify
   that the result survives a reload or fresh session.

4. **Check a relevant boundary.** Test one case that could distinguish a
   working journey from a partial one. Examples include an older assigned
   form after a new version is published, a repeated submission, or a
   second synthetic mother who should see only her own records.

5. **Record what actually ran.** Mark each expected result as pass, fail,
   or not run. If a step uses mocks or a missing backend endpoint blocks
   the rest, identify that boundary in the results.

## Output

Use the results template or the PR summary. Include the tested commit,
environment, synthetic starting state, expected and observed results,
and evidence for any failures. Open a handoff if someone else needs to
continue the check.
