# Service integration

Use this workflow when connecting MotherCare to an external service, such
as a reminder provider, scheduling platform, or resource directory.

If the provider or approach is still open, start with Technical Research.
Follow the root `AGENTS.md` before granting access, changing credentials,
sending real messages, or making changes to shared environments.

## Inputs

- The user-facing outcome and the chosen service, if one has been approved.
- The relevant MotherCare domain context, current backend code, and
  `docs/ai/REPO-MAP.md`.
- The provider's official documentation for the API and version in use.
- The data the service needs, the environments it will run in, and how
  MotherCare should behave when it is unavailable.

## Design the integration

1. **Find the entry point.** Trace where the workflow starts today. Decide
   which MotherCare code owns the action and which data the provider owns.
   Reuse the project's existing client or service patterns where they fit.

2. **Define the boundary.** Specify the request, response, and minimum data
   the provider needs. Keep provider credentials on the backend. Identify
   the required permissions and which local, test, or deployed configuration
   supplies them. If the provider sends callbacks, verify how MotherCare
   authenticates them and associates them with the right record.

3. **Define the failure behavior.** Decide what MotherCare records and what
   the user sees if the provider is slow, unavailable, or returns an error.
   If a timeout leaves the outcome uncertain, account for it before retrying.
   Where a repeated request or callback could duplicate an action, define how
   the integration recognizes work it has already processed.

4. **Keep the implementation small.** Keep provider-specific requests and
   responses at the integration boundary. Explain which Spring facilities
   the change needs, what MotherCare already has, and why any new dependency
   or abstraction earns its place.

5. **Plan verification and rollout.** Use a stub or a provider sandbox with
   synthetic records. Cover success and the relevant failure cases. Describe
   how to disable the integration if it causes problems and what happens to
   work already in progress.

## Output

Provide an integration proposal with:

- The MotherCare entry point and the provider's responsibility.
- Data exchanged, credentials required, and permission scope.
- Timeout, retry, duplicate handling, and user-visible failure behavior.
- Files likely to change, any new dependencies, and the test plan.
- The smallest first change and any approvals needed to make or run it.

For a design request, stop after the proposal. If implementation is in scope,
follow the approval rules and record what was verified in the PR results.
Record confirmed provider or architecture decisions in `DECISIONS.md`.
