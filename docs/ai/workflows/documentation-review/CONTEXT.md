# Documentation review

Use this workflow to check MotherCare documentation against code, tests, or
a pull request. Review read-only by default. Apply documentation fixes when
the request includes editing.

## Inputs

- The documents and audience in scope.
- The target commit or working tree and, for a PR, the affected apps and
  contracts. For a merged PR, use its merge commit unless the request
  targets a later revision.
- The relevant domain context, [repository map](../../REPO-MAP.md), and
  [confirmed decisions](../../DECISIONS.md).

## Review the documentation

1. **Find the affected claims.** Start with the named docs and the change
   under review. Follow relevant links to app READMEs, domain guides, and
   source comments that describe the same behavior.
2. **Verify against the implementation.** Trace the normal callers and
   boundaries in the active code. Check both portals when the contract is
   shared. Confirm routes, request and response examples, role and record
   scope, and setup commands when they appear in the document.
3. **Check linked paths and evidence.** Resolve file links relative to the
   document and verify paths, anchors, and file names. Establish whether
   test evidence covers the target revision and environment. Distinguish
   discrepancies you verified in code from behavior that needs a runtime
   check. Follow the root [project instructions](../../../../AGENTS.md) if
   starting the backend or running tests needs a database target check.
4. **Report or fix the discrepancies.** Prioritize instructions that could
   mislead a reader about access, data, or setup. Cite the document line,
   source evidence, and suggested correction. When edits are requested,
   preserve accurate text and recheck the affected claims and links after
   editing.

## Output

Report the reviewed revision, findings, and open checks. Use the existing
[validation results template](../../templates/results.md) when there are
multiple scenarios to record. If a discrepancy needs a code change, surface
it with evidence so it can be scoped through the appropriate workflow.
