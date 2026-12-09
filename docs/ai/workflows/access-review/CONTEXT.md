# Access review

Use this workflow when a change affects sign-in, roles, protected actions,
record ownership, visibility, or removal of access. Follow the root
`AGENTS.md` before changing authentication or permissions.

## Inputs

- The feature, record, and actions being reviewed.
- `docs/ai/domains/identity-access/CONTEXT.md` and the affected domain context.
- Confirmed access decisions, current backend checks, and synthetic accounts.

## Review access

1. **Write the expected permissions.** For each relevant actor, identify
   the action, the records it applies to, and which fields can be returned
   or changed. Cite the confirmed rule. Mark open product decisions before
   interpreting a test result.

2. **Trace enforcement.** Follow the signed-in identity and application role
   to the backend check for the specific action and record. Inspect frontend
   guards separately so you can distinguish UI behavior from backend access.

3. **Verify allowed and denied cases.** Use synthetic accounts and records.
   Check unauthenticated access, an authorized actor, and an actor who
   should be denied. Include record scope, list results, and exports when
   they are part of the change.

4. **Check session behavior if access changes.** For role removal or account
   deactivation, verify what happens to an already-signed-in user. For writes
   from the browser, verify the expected session and CSRF behavior.

5. **Separate design from implementation.** Mark unavailable roles, missing
   backend checks, and unexercised scenarios explicitly. Use the root
   approval process before changing any permission.

## Output

Record the tested commit, environment, and an access matrix with:
- Actor, action, and record scope.
- Expected and observed results.
- Backend enforcement location and evidence.
- Open policy questions or checks that could not run.
