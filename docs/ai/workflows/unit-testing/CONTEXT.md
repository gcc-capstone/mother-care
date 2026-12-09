# Unit testing

Use this workflow to review or write focused tests for a rule, calculation,
mapping, or decision that can be exercised in isolation.

1. **Identify the behavior and callers.** Trace the unit to an active
   MotherCare entry point. Check existing tests and identify the exact
   regression or edge case a focused test would catch before adding one.
2. **Choose representative cases.** Use synthetic inputs that exercise
   the changed rule, relevant boundaries, and expected error handling.
   Assert observable results or side effects that callers rely on.
3. **Use the app's existing tooling.** Check the active Gradle project or
   frontend manifest for the test runner and conventions. Keep unit tests
   independent of live databases and external services. When an app has
   no unit runner, report that gap and identify the checks available.
   Consider tooling changes separately if coverage requires them.
4. **Check the limits of the evidence.** A Spring context-load test shows
   that the context starts. Use integration or journey tests to verify
   wiring, database behavior, and real session or access boundaries.
   Record the test cases, command, revision, and results using the
   [Testing workflow](../testing/CONTEXT.md).
