# Refactoring

Use this workflow to simplify existing code, remove meaningful duplication,
or make a component or service easier to change. If the request changes
user-visible behavior, use the Feature Change workflow for that part.

## Inputs

- The code in scope and the concrete problem it causes.
- The relevant domain context, current callers, and existing tests.
- Any API contracts or confirmed project decisions the change must preserve.

## Make the change

1. **Name the problem.** Identify what makes the code hard to maintain.
   For example, two copies of a rule may drift, or a service may have
   responsibilities that make its behavior difficult to test.

2. **Establish the behavior to preserve.** Trace the normal entry points
   and affected callers. Check relevant edge cases, error handling, API
   responses, and authorization checks. Where the existing checks miss
   a behavior that could regress, add a focused check if needed.

3. **Choose the smallest useful cleanup.** Start with the code and patterns
   already in the repo. Extract shared code when the callers truly share
   the same rule and can benefit from changing it together. Account for
   build boundaries before sharing code across the two frontends.

4. **Keep the diff focused.** Leave unrelated formatting, file moves, and
   cleanup for separate work. If the change needs a new dependency, a
   different API contract, or a change to permissions or persistence,
   surface that scope before proceeding. Follow the root approval rules.

5. **Verify the result.** Run the relevant checks and exercise the entry
   points affected by the change. Record what was verified and any
   behavior that could not be checked in the current environment.

## Output

In the PR summary or results file, record:
- The maintenance problem and what was simplified.
- The affected callers and the behavior verified.
- Checks run and any remaining gaps.
