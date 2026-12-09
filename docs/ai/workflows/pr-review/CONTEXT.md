# Pull request review

Use this workflow to assess a MotherCare PR before merge. Review the change
as it stands. Make edits only if the user also asks for fixes.

## Inputs

- The PR goal, acceptance criteria, base branch, and current head commit.
- The diff, affected callers, and relevant domain rules and decisions.
- Test results, screenshots, or handoffs relevant to the changed behavior.

## Review the change

1. **Check it against the request.** Read the diff and trace the affected
   behavior through its normal entry point. Identify missing requirements
   and unintended changes to existing behavior.

2. **Follow affected boundaries.** When the change crosses Admin Web,
   Mother PWA, and the backend, check the contract on both sides. Where
   relevant, review record access, existing data, and failure or retry behavior.

3. **Check protected changes.** If the PR changes schema, permissions, or
   deployment behavior, check which approvals are required and whether the
   evidence covers the proposed change and target. Follow `AGENTS.md`.

4. **Verify the evidence matches the diff.** Check the commit that was
   tested. If the PR moved, identify whether later changes affect those
   results. Separate checks you ran from results reported by the author.

5. **Report actionable findings.** Put the highest-impact issues first.
   For each finding, give the file and line, the affected behavior, and
   what should be fixed or verified. Put open questions and untested areas
   in a separate section. If no actionable issues surfaced, say so and
   name any meaningful validation gaps.

## Output

Return the review with findings, evidence, and any remaining checks.
Use [PR Review Discussion](../pr-review-discussion/CONTEXT.md) when the
user wants to go through findings together.
Post review comments only when asked. Merging requires separate approval
under the root `AGENTS.md`.
