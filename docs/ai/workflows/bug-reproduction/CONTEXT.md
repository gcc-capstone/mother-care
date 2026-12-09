# Bug reproduction

Use this workflow when someone reports behavior that differs from what
MotherCare should do. Establish the failure and its scope before choosing
a fix.

## Inputs

- The report, expected behavior, and any existing evidence.
- The branch or commit, app, environment, and relevant user role.
- The relevant domain context, code, tests, and synthetic fixtures.

## Reproduce and investigate

1. **Confirm the expected behavior.** Check the relevant test, issue,
   approved design, or recorded decision. If the expectation is unclear,
   record that before treating the difference as a defect.

2. **Create the smallest repeatable case.** Set up the starting state with
   synthetic data. Record the actor, action, expected result, and observed
   result. Note whether it happens consistently.

3. **Find the first point where the result diverges.** Follow the relevant
   UI, request, backend logic, and persistence. For a cross-app issue,
   establish whether the first app saved the change and whether the other
   app read it. Identify fixtures and mock calls explicitly.

4. **Separate evidence from suspected causes.** Cite the code, test, or
   sanitized output that supports each finding. If you cannot reproduce
   the failure, record what you tried and what information is still needed.

5. **Leave a repeatable check.** If implementation is in scope, fix the
   confirmed cause and rerun the original scenario. Add a focused
   regression check when existing coverage would miss the bug.

## Output

Save the reproduction in the issue, PR, or local results file. Include the
tested commit, environment, minimal steps, expected and observed behavior,
and the first verified divergence. Create a handoff if someone else needs
to continue the investigation.
