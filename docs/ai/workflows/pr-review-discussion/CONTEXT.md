# PR review discussion

Use this workflow to review an open or merged MotherCare PR with the user
and discuss the findings one at a time. Follow the
[PR Review workflow](../pr-review/CONTEXT.md) for the technical review.

## Gather the context

1. **Pin the revision.** Read the PR description, diff, review threads, and
   check results. Use the head and base for an open PR or the merge commit
   for a merged PR, unless the user specifies another revision. Check that
   existing findings and test results still apply.
2. **Load MotherCare project memory.** Read the [context map](../../CONTEXT.md),
   [decision record](../../DECISIONS.md), [repository map](../../REPO-MAP.md),
   and relevant domain guides. Read linked issues, handoffs, validation
   records, and relevant MotherCare project notes available in the session.
3. **Load relevant design files.** For a UI or workflow finding, start with
   the design linked from the PR or issue. Check
   [MotherCare’s Figma index](../../../figma.md),
   [meeting notes](../../../meeting-notes.md), and the
   [UI prototype](../../../../ui-prototype/) when they cover the change.
   Inspect accessible design frames or boards and cite the version, node,
   or section when available. Identify sources you could not access.
4. **Resolve disagreements using evidence.** Use active code and tests to
   establish behavior and confirmed decisions to establish intent. Check the
   status of a design before treating a difference from it as a defect.
   Cite both sources when the code, decisions, and design disagree.

## Discuss the findings

1. **Show the findings first.** Number them in order of impact. Give the
   affected behavior, who encounters it, and the code, test, or design
   evidence. Identify open product questions and unverified scenarios.
2. **Open one finding at a time.** Start with the highest-impact finding
   unless the user picks another. Explain the claim, the strongest
   competing interpretation, and what evidence or synthetic check could
   settle the disagreement. Give the user space to respond before moving on.
3. **Revise the review as evidence changes.** Check the user's objection
   against the implementation or confirmed intent. Narrow or withdraw the
   finding when the evidence warrants it. Keep unresolved questions visible
   and record what decision or check would resolve them.

## Before recommending approval

- Complete [PR Review](../pr-review/CONTEXT.md) and account for unresolved
  findings and applicable project approvals.
- Follow [Documentation Review](../documentation-review/CONTEXT.md) for
  affected docs and examples. If a documentation change is needed, use
  [Code Documentation](../code-documentation/CONTEXT.md) to draft or update
  it when editing is in scope.
- Follow [Testing](../testing/CONTEXT.md) to assess checks for the reviewed
  revision and [Unit Testing](../unit-testing/CONTEXT.md) to evaluate
  coverage for changed rules and edge cases. Use the appropriate
  cross-app, access, or schema workflow for behavior that needs those checks.
- Withhold an approval recommendation while a blocking finding or a
  material documentation or testing gap is open. Explain what would
  resolve it. For a merged PR, report the remaining follow-up.

## Close out

Summarize the revision, findings that stand, findings revised or withdrawn,
and agreed follow-up. Keep the discussion and recommendation in chat by
default. Submit a GitHub review only when explicitly requested. Submit an
approval only after completing the applicable checks above and concluding
that the evidence supports approval. Follow the root
[project instructions](../../../../AGENTS.md) for edits and protected actions.
